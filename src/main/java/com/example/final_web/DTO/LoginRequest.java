package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = MessageConstants.VAL_USERNAME_REQUIRED)
    private String username;

    @NotBlank(message = MessageConstants.VAL_PASSWORD_REQUIRED)
    private String password;

    private String role; // Quản trị viên, Sinh viên, Giảng viên
}
