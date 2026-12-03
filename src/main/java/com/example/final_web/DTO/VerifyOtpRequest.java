package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifyOtpRequest {

    @NotBlank(message = MessageConstants.VAL_ACCOUNT_REQUIRED)
    private String username;

    @NotBlank(message = MessageConstants.VAL_OTP_REQUIRED)
    @Size(min = 5, max = 6, message = MessageConstants.VAL_OTP_SIZE)
    private String otpCode;
}
