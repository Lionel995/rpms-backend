package ResourcePortofolioManager.rpms.service.impl;

import ResourcePortofolioManager.rpms.models.dto.request.*;
import ResourcePortofolioManager.rpms.models.dto.response.*;
import ResourcePortofolioManager.rpms.models.entity.*;
import ResourcePortofolioManager.rpms.repository.*;
import ResourcePortofolioManager.rpms.security.JwtUtil;
import ResourcePortofolioManager.rpms.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final OtpTokenRepository otpTokenRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Override
    public AuthResponse login(LoginRequest request) {
        // authenticate email & password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // always send OTP on every login
        sendOtp(user.getEmail());

        return new AuthResponse(null, user.getRole().name(),
                user.getEmail(), user.getPreferredName(), user.isFirstLogin());
    }

    @Override
    public MessageResponse verifyOtp(VerifyOtpRequest request) {
        OtpToken otpToken = otpTokenRepository
                .findTopByEmailOrderByExpiresAtDesc(request.getEmail())
                .orElseThrow(() -> new RuntimeException("No OTP found for this email"));

        if (otpToken.isUsed()) {
            throw new RuntimeException("OTP already used");
        }

        if (otpToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired");
        }

        if (!otpToken.getOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        // mark OTP as used
        otpToken.setUsed(true);
        otpTokenRepository.save(otpToken);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // first login → force password change, no token
        if (user.isFirstLogin()) {
            return new MessageResponse("OTP verified. Please set your new password.");
        }

        // normal login → return token
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new MessageResponse("OTP verified successfully.", token);
    }

    @Override
public MessageResponse changePassword(ChangePasswordRequest request) {
    if (!request.getNewPassword().equals(request.getConfirmPassword())) {
        throw new RuntimeException("Passwords do not match");
    }

    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("User not found"));

    user.setPassword(passwordEncoder.encode(request.getNewPassword()));
    user.setFirstLogin(false);
    userRepository.save(user);

    // 🔥 Generate token immediately after password change
    String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

    return new MessageResponse(
            "Password changed successfully.",
            token // 👈 return token so user stays authenticated
    );
}

    // helper: generate and send OTP
    private void sendOtp(String email) {

    // 🔥 Check last OTP
    otpTokenRepository.findTopByEmailOrderByExpiresAtDesc(email)
            .ifPresent(existingOtp -> {
                // if last OTP was created recently (e.g. within 60 seconds)
                if (!existingOtp.isUsed() &&
                        existingOtp.getExpiresAt().minusMinutes(9).isAfter(LocalDateTime.now())) {
                    throw new RuntimeException("Please wait before requesting another OTP.");
                }
            });

    // generate new OTP
    String otp = String.valueOf(new Random().nextInt(900000) + 100000);

    OtpToken otpToken = OtpToken.builder()
            .email(email)
            .otp(otp)
            .expiresAt(LocalDateTime.now().plusMinutes(10))
            .used(false)
            .build();

    otpTokenRepository.save(otpToken);

    // send email
    SimpleMailMessage message = new SimpleMailMessage();
    message.setTo(email);
    message.setSubject("RSB IRPMS - Your OTP Code");
    message.setText("Your OTP code is: " + otp +
            "\n\nThis code expires in 10 minutes.\n\nRSB IRPMS System");

    mailSender.send(message);
}

    @Override
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        // check user exists first
        userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("No account found with this email"));

        // reuse existing sendOtp helper
        sendOtp(request.getEmail());

        return new MessageResponse(
                "OTP sent to " + request.getEmail() + ". Please check your email.");
    }

    @Override
    public MessageResponse resendOtp(ResendOtpRequest request) {
        // check user exists
        userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("No account found with this email"));

        // invalidate any existing unused OTP for this email
        otpTokenRepository.findTopByEmailOrderByExpiresAtDesc(request.getEmail())
                .ifPresent(existingOtp -> {
                    existingOtp.setUsed(true); // mark old OTP as used
                    otpTokenRepository.save(existingOtp);
                });

        // send fresh OTP
        sendOtp(request.getEmail());

        return new MessageResponse(
                "A new OTP has been sent to " + request.getEmail() + ". Please check your email.");
    }
}