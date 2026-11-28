package com.example.final_web.service;

import com.example.final_web.dto.UserPermissionRequestDTO;
import com.example.final_web.dto.UserPermissionResponseDTO;

public interface UserPermissionService {
    UserPermissionResponseDTO getUserPermissions(Integer userId);
    UserPermissionResponseDTO updateUserPermissions(Integer userId, UserPermissionRequestDTO request);
}
