package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping(APIConstants.AUTH_API)
public interface AuthRest {

    @GetMapping("/csrf")
    ResponseEntity<ApiResponse<Map<String, String>>> csrf();

    @PostMapping("/login")
    ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request);

    @PostMapping("/google")
    ResponseEntity<ApiResponse<LoginResponse>> loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request);

    @PostMapping("/logout")
    ResponseEntity<ApiResponse<Void>> logout(@RequestHeader(value = "Authorization", required = false) String authHeader);

    @PostMapping("/forgot-password")
    ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request);

    @PostMapping("/verify-otp")
    ResponseEntity<ApiResponse<Map<String, Object>>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request);

    @PostMapping("/reset-password")
    ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request);

    @PostMapping("/change-password")
    ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request);

    @PutMapping("/profile")
    ResponseEntity<ApiResponse<UserResponseDTO>> updateProfile(@Valid @RequestBody UpdateProfileRequest request);

    @GetMapping("/me")
    ResponseEntity<ApiResponse<UserResponseDTO>> getCurrentUser(@RequestParam(required = false) String username);
}
