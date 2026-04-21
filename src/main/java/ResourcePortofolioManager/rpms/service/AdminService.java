package ResourcePortofolioManager.rpms.service;

import ResourcePortofolioManager.rpms.models.dto.request.*;
import ResourcePortofolioManager.rpms.models.dto.response.*;
import ResourcePortofolioManager.rpms.models.entity.*;
import ResourcePortofolioManager.rpms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final DivisionRepository divisionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    // ─── DIVISION ────────────────────────────────────────────

    public DivisionResponse createDivision(CreateDivisionRequest request) {
        if (divisionRepository.findByName(request.getName()).isPresent()) {
            throw new RuntimeException("Division with this name already exists");
        }

        Division division = Division.builder()
                .name(request.getName())
                .shortName(request.getShortName())
                .description(request.getDescription())
                .build();

        divisionRepository.save(division);

        return new DivisionResponse(division.getId(), division.getName(), division.getShortName(),
                division.getDescription());
    }

    public List<DivisionResponse> getAllDivisions() {
        return divisionRepository.findAll()
                .stream()
                .map(d -> new DivisionResponse(d.getId(), d.getName(), d.getShortName(), d.getDescription()))
                .collect(Collectors.toList());
    }

    // ─── USER ────────────────────────────────────────────────

    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User with this email already exists");
        }

        Division division = null;
        if (request.getDivisionId() != null) {
            division = divisionRepository.findById(UUID.fromString(request.getDivisionId()))
                    .orElseThrow(() -> new RuntimeException("Division not found"));
        }

        // generate default password
        String defaultPassword = "RSB@" + request.getFirstName() + "123";

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(defaultPassword))
                .telephone(request.getTelephone())
                .address(request.getAddress())
                .preferredName(request.getPreferredName() != null
                        ? request.getPreferredName()
                        : request.getFirstName())
                .role(request.getRole())
                .division(division)
                .isFirstLogin(true)
                .build();

        userRepository.save(user);

        // send default password to user email
        sendWelcomeEmail(user.getEmail(), user.getFirstName(), defaultPassword);

        return mapToUserResponse(user);
    }

    public List<UserResponse> getAllUsers(String role, String divisionId) {
        return userRepository.findAll()
                .stream()
                .filter(u -> role == null ||
                        u.getRole().name().equalsIgnoreCase(role))
                .filter(u -> divisionId == null || (u.getDivision() != null &&
                        u.getDivision().getId().toString().equals(divisionId)))
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToUserResponse(user);
    }

    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));

    // basic info
    if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
    if (request.getLastName() != null) user.setLastName(request.getLastName());
    if (request.getTelephone() != null) user.setTelephone(request.getTelephone());
    if (request.getAddress() != null) user.setAddress(request.getAddress());
    if (request.getPreferredName() != null) user.setPreferredName(request.getPreferredName());

    // confidential — admin only
    if (request.getEmail() != null) {
        // check email not taken by another user
        userRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new RuntimeException("Email already in use by another user");
            }
        });
        user.setEmail(request.getEmail());
    }
    if (request.getRole() != null) user.setRole(request.getRole());
    if (request.getDivisionId() != null) {
        Division division = divisionRepository
                .findById(UUID.fromString(request.getDivisionId()))
                .orElseThrow(() -> new RuntimeException("Division not found"));
        user.setDivision(division);
    }

    userRepository.save(user);
    return mapToUserResponse(user);
}

    // ─── HELPERS ─────────────────────────────────────────────

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getTelephone(),
                user.getAddress(),
                user.getPreferredName(),
                user.getRole().name(),

                user.getDivision() != null ? user.getDivision().getName() : "N/A");
    }

    private void sendWelcomeEmail(String email, String firstName, String defaultPassword) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Welcome to RSB IRPMS System");
        message.setText(
                "Dear " + firstName + ",\n\n" +
                        "Your account has been created successfully.\n\n" +
                        "Your login credentials:\n" +
                        "Email: " + email + "\n" +
                        "Password: " + defaultPassword + "\n\n" +
                        "You will be required to verify your identity and change your password on first login.\n\n" +
                        "RSB IRPMS System");
        mailSender.send(message);
    }
}