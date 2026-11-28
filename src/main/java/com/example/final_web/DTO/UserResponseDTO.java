package com.example.final_web.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private Integer userId;
    private String username;
    private String email;
    private String fullName;
    private String role;
    private String avatarUrl;
    private String phoneNumber;
    private String department;
    private String identifierCode;
    private String status;
}
