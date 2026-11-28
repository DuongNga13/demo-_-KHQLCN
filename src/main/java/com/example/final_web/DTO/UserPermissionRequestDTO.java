package com.example.final_web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPermissionRequestDTO {

    @NotBlank(message = "Vai trò không được để trống")
    private String role;

    @NotNull(message = "Danh sách phân quyền phân hệ không được để trống")
    @Valid
    private Map<String, ModulePermissionDTO> modules;
}
