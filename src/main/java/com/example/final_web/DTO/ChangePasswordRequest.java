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
public class ChangePasswordRequest {

    @NotBlank(message = MessageConstants.VAL_USERNAME_REQUIRED)
    private String username;

    @NotBlank(message = MessageConstants.VAL_OLD_PASSWORD_REQUIRED)
    private String oldPassword;

    @NotBlank(message = MessageConstants.VAL_NEW_PASSWORD_REQUIRED)
    @Size(min = 6, max = 100, message = MessageConstants.VAL_NEW_PASSWORD_SIZE)
    private String newPassword;

    @NotBlank(message = MessageConstants.VAL_CONFIRM_PASSWORD_REQUIRED)
    private String confirmPassword;
}
