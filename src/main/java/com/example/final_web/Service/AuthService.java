package com.example.final_web.service;

import com.example.final_web.dto.*;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse loginWithGoogle(GoogleLoginRequest request);
    void forgotPassword(ForgotPasswordRequest request);
    boolean verifyOtp(VerifyOtpRequest request);
    void resetPassword(ResetPasswordRequest request);
    void changePassword(ChangePasswordRequest request);
    UserResponseDTO updateProfile(UpdateProfileRequest request);
    UserResponseDTO getCurrentUser(String username);
}
