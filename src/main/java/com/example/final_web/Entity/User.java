package com.example.final_web.entity;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "role", nullable = false, length = 20)
    private String role; // Admin, Lecturer, Student

    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "identifier_code", length = 50)
    private String identifierCode; // QT-001, Giảng viên-002, etc.

    @Column(name = "status", length = 30)
    private String status; // Hoạt động, Tạm khóa

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // ==================== MAPPER METHODS ====================
    public static User toEntity(UserRequestDTO dto) {
        if (dto == null) return null;
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(dto.getPassword() != null ? dto.getPassword() : "");
        user.setFullName(dto.getFullName());
        user.setRole(dto.getRole());
        user.setAvatarUrl(dto.getAvatarUrl());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setDepartment(dto.getDepartment());
        user.setIdentifierCode(dto.getIdentifierCode());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : "Hoạt động");
        return user;
    }

    public static UserResponseDTO toDTO(User entity) {
        if (entity == null) return null;
        UserResponseDTO dto = new UserResponseDTO();
        dto.setUserId(entity.getUserId());
        dto.setUsername(entity.getUsername());
        dto.setEmail(entity.getEmail());
        dto.setFullName(entity.getFullName());
        dto.setRole(entity.getRole());
        dto.setAvatarUrl(entity.getAvatarUrl());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setDepartment(entity.getDepartment());
        dto.setIdentifierCode(entity.getIdentifierCode());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    public static void updateEntity(User entity, UserRequestDTO dto) {
        if (entity == null || dto == null) return;
        if (dto.getFullName() != null) entity.setFullName(dto.getFullName());
        if (dto.getEmail() != null) entity.setEmail(dto.getEmail());
        if (dto.getRole() != null) entity.setRole(dto.getRole());
        if (dto.getAvatarUrl() != null) entity.setAvatarUrl(dto.getAvatarUrl());
        if (dto.getPhoneNumber() != null) entity.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getDepartment() != null) entity.setDepartment(dto.getDepartment());
        if (dto.getIdentifierCode() != null) entity.setIdentifierCode(dto.getIdentifierCode());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
    }
}
