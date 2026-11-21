package com.example.final_web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifyOtpRequest {

    @NotBlank(message = "Tên tài khoản không được để trống")
    private String username;

    @NotBlank(message = "Mã OTP không được để trống")
    @Size(min = 5, max = 6, message = "Mã OTP phải có 5 hoặc 6 chữ số")
    private String otpCode;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getOtpCode() { return otpCode; }
    public void setOtpCode(String otpCode) { this.otpCode = otpCode; }
}
