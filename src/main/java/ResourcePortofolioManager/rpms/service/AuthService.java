package ResourcePortofolioManager.rpms.service;

import ResourcePortofolioManager.rpms.models.dto.request.*;
import ResourcePortofolioManager.rpms.models.dto.response.*;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    MessageResponse verifyOtp(VerifyOtpRequest request);
    MessageResponse changePassword(ChangePasswordRequest request);
    MessageResponse forgotPassword(ForgotPasswordRequest request);
    MessageResponse resendOtp(ResendOtpRequest request);
}