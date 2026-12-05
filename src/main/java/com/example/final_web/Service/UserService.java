package com.example.final_web.service;

import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;

import java.util.Map;

public interface UserService {
    PageResponse<UserResponseDTO> getUsers(String keyword, String department, String role, String status, int page, int size);
    Map<String, Long> getUserStats();
    PageResponse<UserResponseDTO> getPendingLecturers(int page, int size);
    UserResponseDTO getUserById(Integer userId);
    UserResponseDTO createUser(UserRequestDTO request);
    UserResponseDTO updateUser(Integer userId, UserRequestDTO request);
    void deleteUser(Integer userId);
    UserResponseDTO changeStatus(Integer userId, String status);
    UserResponseDTO approveLecturer(Integer userId);
    UserResponseDTO rejectLecturer(Integer userId);
    Map<String, Object> getLecturerWorks(Integer userId);
}
