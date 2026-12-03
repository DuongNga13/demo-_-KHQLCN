package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProfileRequest {

    @NotBlank(message = MessageConstants.VAL_USERNAME_REQUIRED)
    private String username;

    @NotBlank(message = MessageConstants.VAL_FULLNAME_REQUIRED)
    @Size(max = 100, message = MessageConstants.VAL_FULLNAME_MAX)
    private String fullName;

    @NotBlank(message = MessageConstants.VAL_EMAIL_REQUIRED)
    @Email(message = MessageConstants.VAL_EMAIL_INVALID)
    @Size(max = 100, message = MessageConstants.VAL_EMAIL_MAX)
    private String email;

    @Pattern(regexp = "^$|^(0|\\+84)[0-9]{9,10}$", message = MessageConstants.VAL_PHONE_INVALID)
    private String phone;

    @Size(max = 100, message = MessageConstants.VAL_DEPARTMENT_MAX)
    private String department;
}
