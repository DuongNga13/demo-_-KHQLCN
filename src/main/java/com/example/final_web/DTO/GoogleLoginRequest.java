package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoogleLoginRequest {

    @Email(message = MessageConstants.VAL_EMAIL_INVALID)
    private String email;

    @Size(max = 20, message = MessageConstants.VAL_ROLE_MAX)
    private String role;

    @Size(max = 100, message = MessageConstants.VAL_FULLNAME_MAX)
    private String fullName;

    private String idToken;
}
