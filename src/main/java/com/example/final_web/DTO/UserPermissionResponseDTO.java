package com.example.final_web.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPermissionResponseDTO {
    private Integer userId;
    private String code;
    private String email;
    private String role;
    private Map<String, ModulePermissionDTO> modules;
}
