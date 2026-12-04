package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResetPasswordRequest {

    @NotBlank(message = MessageConstants.VAL_ACCOUNT_REQUIRED)
    @JsonAlias("account")
    private String username;

    @NotBlank(message = MessageConstants.VAL_OTP_REQUIRED)
    @JsonAlias("resetToken")
    private String otpCode;

    @NotBlank(message = MessageConstants.VAL_NEW_PASSWORD_REQUIRED)
    @Size(min = 6, message = MessageConstants.VAL_NEW_PASSWORD_MIN)
    private String newPassword;

    private String confirmPassword;
}
