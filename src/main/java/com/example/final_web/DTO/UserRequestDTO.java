package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequestDTO {

    @NotBlank(message = MessageConstants.VAL_USERNAME_REQUIRED)
    @Size(min = 3, max = 50, message = MessageConstants.VAL_USERNAME_SIZE)
    private String username;

    @NotBlank(message = MessageConstants.VAL_EMAIL_REQUIRED)
    @Email(message = MessageConstants.VAL_EMAIL_INVALID)
    private String email;

    @Size(min = 6, message = MessageConstants.VAL_NEW_PASSWORD_MIN)
    private String password;

    @NotBlank(message = MessageConstants.VAL_FULLNAME_REQUIRED)
    private String fullName;

    @NotBlank(message = MessageConstants.VAL_ROLE_REQUIRED)
    private String role; // Admin, Lecturer, Student

    private String avatarUrl;
    private String phoneNumber;
    private String department;
    private String identifierCode;
    private String status;
}
