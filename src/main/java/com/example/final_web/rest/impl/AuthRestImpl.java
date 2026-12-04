package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.config.TokenStore;
import com.example.final_web.dto.*;
import com.example.final_web.rest.AuthRest;
import com.example.final_web.service.AuthService;
import com.example.final_web.service.impl.AuthServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthRestImpl implements AuthRest {

    private final AuthService authService;
    private final TokenStore tokenStore;

    public AuthRestImpl(AuthService authService, TokenStore tokenStore) {
        this.authService = authService;
        this.tokenStore = tokenStore;
    }

    @Override
    public ResponseEntity<ApiResponse<Map<String, String>>> csrf() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("token", "stateless-bearer")));
    }

    @Override
    public ResponseEntity<ApiResponse<LoginResponse>> login(LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_LOGIN_SUCCESS, response));
    }

    @Override
    public ResponseEntity<ApiResponse<LoginResponse>> loginWithGoogle(GoogleLoginRequest request) {
        LoginResponse response = authService.loginWithGoogle(request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_LOGIN_SUCCESS, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> logout(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            tokenStore.remove(authHeader.substring(7).trim());
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(ApiResponse.ok("Đăng xuất thành công", null));
    }

    @Override
    public ResponseEntity<ApiResponse<String>> forgotPassword(ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_OTP_SENT));
    }

    @Override
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyOtp(VerifyOtpRequest request) {
        boolean valid = authService.verifyOtp(request);
        String resetToken = valid && authService instanceof AuthServiceImpl impl
                ? impl.issueResetToken(request.getUsername())
                : null;
        return ResponseEntity.ok(ApiResponse.ok(
                MessageConstants.MSG_OTP_VERIFIED,
                resetToken != null ? Map.of("valid", true, "resetToken", resetToken) : Map.of("valid", false)
        ));
    }

    @Override
    public ResponseEntity<ApiResponse<String>> resetPassword(ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_PASSWORD_RESET));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> changePassword(ChangePasswordRequest request) {
        authService.changePassword(request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_PASSWORD_RESET, null));
    }

    @Override
    public ResponseEntity<ApiResponse<UserResponseDTO>> updateProfile(UpdateProfileRequest request) {
        UserResponseDTO response = authService.updateProfile(request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_PROFILE_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<UserResponseDTO>> getCurrentUser(String username) {
        UserResponseDTO user = authService.getCurrentUser(username);
        return ResponseEntity.ok(ApiResponse.ok(user));
    }
}
