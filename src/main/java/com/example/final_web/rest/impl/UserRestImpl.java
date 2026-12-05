package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.exception.UnauthorizedException;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.UserPermissionRequestDTO;
import com.example.final_web.dto.UserPermissionResponseDTO;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;
import com.example.final_web.entity.User;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.rest.UserRest;
import com.example.final_web.service.UserPermissionService;
import com.example.final_web.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class UserRestImpl implements UserRest {

    private final UserService userService;
    private final UserPermissionService userPermissionService;
    private final UserDAO userDAO;

    public UserRestImpl(UserService userService, UserPermissionService userPermissionService, UserDAO userDAO) {
        this.userService = userService;
        this.userPermissionService = userPermissionService;
        this.userDAO = userDAO;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> getUsers(
            String keyword, String department, String role, String status, int page, int size) {
        PageResponse<UserResponseDTO> response = userService.getUsers(keyword, department, role, status, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUserStats() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserStats()));
    }

    @Override
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(Integer id) {
        UserResponseDTO response = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<UserResponseDTO>> createUser(UserRequestDTO request) {
        UserResponseDTO response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(Integer id, UserRequestDTO request) {
        UserResponseDTO response = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteUser(Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }

    @Override
    public ResponseEntity<ApiResponse<UserResponseDTO>> changeStatus(
            Integer id, String status, Map<String, String> body) {
        String raw = (status != null && !status.isBlank())
                ? status
                : (body != null ? body.get("status") : null);
        String normalized = raw == null ? "" : raw.trim().toLowerCase();
        String targetStatus = "active".equals(normalized) ? "Hoạt động"
                : ("locked".equals(normalized) ? "Tạm khóa" : raw);
        UserResponseDTO response = userService.changeStatus(id, targetStatus);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<UserPermissionResponseDTO>> getMyEffectivePermissions() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new UnauthorizedException(MessageConstants.ERR_AUTH_001);
        }
        User user = userDAO.findByUsername(auth.getName())
                .orElseThrow(() -> new UnauthorizedException(MessageConstants.ERR_AUTH_001));
        return ResponseEntity.ok(ApiResponse.ok(userPermissionService.getUserPermissions(user.getUserId())));
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> getPendingLecturers(int page, int size) {
        PageResponse<UserResponseDTO> response = userService.getPendingLecturers(page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<UserResponseDTO>> approveLecturer(Integer id) {
        UserResponseDTO response = userService.approveLecturer(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_USER_APPROVED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<UserResponseDTO>> rejectLecturer(Integer id) {
        UserResponseDTO response = userService.rejectLecturer(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_USER_REJECTED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<UserPermissionResponseDTO>> getUserPermissions(Integer id) {
        UserPermissionResponseDTO response = userPermissionService.getUserPermissions(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<UserPermissionResponseDTO>> updateUserPermissions(Integer id, UserPermissionRequestDTO request) {
        UserPermissionResponseDTO response = userPermissionService.updateUserPermissions(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_PERMISSION_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLecturerWorks(Integer id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getLecturerWorks(id)));
    }
}
