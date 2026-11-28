package com.example.final_web.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModulePermissionDTO {
    private boolean create;
    private boolean edit;
    private boolean delete;
}
