package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.UserPermissionRequestDTO;
import com.example.final_web.dto.UserPermissionResponseDTO;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping(APIConstants.USERS_API)
public interface UserRest {

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> getUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/stats")
    ResponseEntity<ApiResponse<Map<String, Long>>> getUserStats();

    @GetMapping("/{id}")
    ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(@PathVariable Integer id);

    @PostMapping
    ResponseEntity<ApiResponse<UserResponseDTO>> createUser(@Valid @RequestBody UserRequestDTO request);

    @PutMapping("/{id}")
    ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody UserRequestDTO request);

    @DeleteMapping("/{id}")
    ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Integer id);

    @PatchMapping("/{id}/status")
    ResponseEntity<ApiResponse<UserResponseDTO>> changeStatus(
            @PathVariable Integer id,
            @RequestParam(required = false) String status,
            @RequestBody(required = false) Map<String, String> body);

    @GetMapping("/me/effective-permissions")
    ResponseEntity<ApiResponse<UserPermissionResponseDTO>> getMyEffectivePermissions();

    @GetMapping("/pending")
    ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> getPendingLecturers(
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @PatchMapping("/{id}/approve")
    ResponseEntity<ApiResponse<UserResponseDTO>> approveLecturer(@PathVariable Integer id);

    @PatchMapping("/{id}/reject")
    ResponseEntity<ApiResponse<UserResponseDTO>> rejectLecturer(@PathVariable Integer id);

    @GetMapping("/{id}/permissions")
    ResponseEntity<ApiResponse<UserPermissionResponseDTO>> getUserPermissions(@PathVariable Integer id);

    @PutMapping("/{id}/permissions")
    ResponseEntity<ApiResponse<UserPermissionResponseDTO>> updateUserPermissions(
            @PathVariable Integer id,
            @Valid @RequestBody UserPermissionRequestDTO request);

    @GetMapping("/{id}/works")
    ResponseEntity<ApiResponse<Map<String, Object>>> getLecturerWorks(@PathVariable Integer id);
}
