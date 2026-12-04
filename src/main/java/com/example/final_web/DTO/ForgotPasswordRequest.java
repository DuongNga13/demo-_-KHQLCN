package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ForgotPasswordRequest {

    @NotBlank(message = MessageConstants.VAL_ACCOUNT_REQUIRED)
    @JsonAlias("account")
    private String username;

    @JsonAlias("phone")
    private String phoneNumber;
}
