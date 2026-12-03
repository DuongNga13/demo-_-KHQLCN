package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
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

    @NotBlank(message = MessageConstants.VAL_ROLE_REQUIRED)
    private String role;

    @NotNull(message = MessageConstants.VAL_PERMISSIONS_REQUIRED)
    @Valid
    private Map<String, ModulePermissionDTO> modules;
}
