package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.UserPermissionRequestDTO;
import com.example.final_web.dto.UserPermissionResponseDTO;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;
import com.example.final_web.service.UserPermissionService;
import com.example.final_web.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.USERS_API)
public class UserRest {

    private final UserService userService;
    private final UserPermissionService userPermissionService;

    public UserRest(UserService userService, UserPermissionService userPermissionService) {
        this.userService = userService;
        this.userPermissionService = userPermissionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> getUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<UserResponseDTO> response = userService.getUsers(keyword, department, role, status, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(@PathVariable Integer id) {
        UserResponseDTO response = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDTO>> createUser(@Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserResponseDTO>> changeStatus(
            @PathVariable Integer id,
            @RequestParam String status) {
        UserResponseDTO response = userService.changeStatus(id, status);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> getPendingLecturers(
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<UserResponseDTO> response = userService.getPendingLecturers(page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<UserResponseDTO>> approveLecturer(@PathVariable Integer id) {
        UserResponseDTO response = userService.approveLecturer(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_USER_APPROVED, response));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<UserResponseDTO>> rejectLecturer(@PathVariable Integer id) {
        UserResponseDTO response = userService.rejectLecturer(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_USER_REJECTED, response));
    }

    @GetMapping("/{id}/permissions")
    public ResponseEntity<ApiResponse<UserPermissionResponseDTO>> getUserPermissions(@PathVariable Integer id) {
        UserPermissionResponseDTO response = userPermissionService.getUserPermissions(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PutMapping("/{id}/permissions")
    public ResponseEntity<ApiResponse<UserPermissionResponseDTO>> updateUserPermissions(
            @PathVariable Integer id,
            @Valid @RequestBody UserPermissionRequestDTO request) {
        UserPermissionResponseDTO response = userPermissionService.updateUserPermissions(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_PERMISSION_UPDATED, response));
    }
}
