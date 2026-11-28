package com.example.final_web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoogleLoginRequest {

    @Email(message = "Email Google không đúng định dạng")
    private String email;

    @Size(max = 20, message = "Vai trò tối đa 20 ký tự")
    private String role;

    @Size(max = 100, message = "Họ và tên tối đa 100 ký tự")
    private String fullName;

    private String idToken;
}
