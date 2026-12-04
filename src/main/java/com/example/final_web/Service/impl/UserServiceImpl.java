package com.example.final_web.service.impl;

import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.UserPageResponseDTO;
import com.example.final_web.common.exception.BadRequestException;
import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.exception.ForbiddenException;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;
import com.example.final_web.entity.User;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final String SOLE_ADMIN_USERNAME = "admin";
    private static final String ROLE_ADMIN = "Admin";

    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;

    public UserServiceImpl(UserDAO userRepository, UserCrudDao userCrudDao) {
        this.userCrudDao = userCrudDao;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponseDTO> getUsers(String keyword, String department, String role, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("userId").descending());
        Page<User> usersPage = userRepository.searchUsers(keyword, department, role, status, pageable);
        List<UserResponseDTO> dtos = usersPage.getContent().stream()
                .map(User::toDTO)
                .toList();
        long totalUsers = userRepository.countActiveNotDeletedUsers();
        long activeUsers = userRepository.countByStatus(AuthServiceImpl.STATUS_ACTIVE);
        return UserPageResponseDTO.of(usersPage, dtos, totalUsers, activeUsers);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getUserStats() {
        long totalUsers = userRepository.countActiveNotDeletedUsers();
        long activeUsers = userRepository.countByStatus(AuthServiceImpl.STATUS_ACTIVE);
        return Map.of(
                "totalUsers", totalUsers,
                "activeUsers", activeUsers
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponseDTO> getPendingLecturers(int page, int size) {
        return getUsers(null, null, "Lecturer", AuthServiceImpl.STATUS_PENDING, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Integer userId) {
        return User.toDTO(findActiveUserById(userId));
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {
        if (ROLE_ADMIN.equalsIgnoreCase(request.getRole())) {
            throw new ForbiddenException(MessageConstants.ERR_AUTH_013);
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException(MessageConstants.ERR_AUTH_003);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(MessageConstants.ERR_AUTH_004);
        }

        User user = User.toEntity(request);
        user.setIsDeleted(Boolean.FALSE);
        User saved = userCrudDao.save(user);
        return User.toDTO(saved);
    }

    @Override
    public UserResponseDTO updateUser(Integer userId, UserRequestDTO request) {
        User user = findActiveUserById(userId);

        boolean isSoleAdmin = SOLE_ADMIN_USERNAME.equalsIgnoreCase(user.getUsername());
        if (!isSoleAdmin && request.getRole() != null && ROLE_ADMIN.equalsIgnoreCase(request.getRole())) {
            throw new ForbiddenException(MessageConstants.ERR_AUTH_013);
        }

        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new DuplicateResourceException(MessageConstants.ERR_AUTH_003);
            }
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException(MessageConstants.ERR_AUTH_004);
            }
        }

        User.updateEntity(user, request);
        User updated = userCrudDao.save(user);
        return User.toDTO(updated);
    }

    @Override
    public void deleteUser(Integer userId) {
        User user = findActiveUserById(userId);
        ensureNotSoleAdmin(user);

        user.setIsDeleted(Boolean.TRUE);
        user.setStatus("Đã xóa");
        userCrudDao.save(user);
    }

    @Override
    public UserResponseDTO changeStatus(Integer userId, String status) {
        User user = findActiveUserById(userId);
        if (!AuthServiceImpl.STATUS_ACTIVE.equalsIgnoreCase(status)) {
            ensureNotSoleAdmin(user);
        }

        user.setStatus(status);
        return User.toDTO(userCrudDao.save(user));
    }

    @Override
    public UserResponseDTO approveLecturer(Integer userId) {
        User user = findActiveUserById(userId);
        if (!AuthServiceImpl.STATUS_PENDING.equalsIgnoreCase(user.getStatus())) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_012);
        }
        user.setStatus(AuthServiceImpl.STATUS_ACTIVE);
        return User.toDTO(userCrudDao.save(user));
    }

    @Override
    public UserResponseDTO rejectLecturer(Integer userId) {
        User user = findActiveUserById(userId);
        if (!AuthServiceImpl.STATUS_PENDING.equalsIgnoreCase(user.getStatus())) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_012);
        }
        user.setStatus(AuthServiceImpl.STATUS_REJECTED);
        return User.toDTO(userCrudDao.save(user));
    }

    private User findActiveUserById(Integer userId) {
        if (userId == null) {
            throw new BadRequestException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        User user = userCrudDao.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_NOT_FOUND_ID, userId)));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_DELETED_ID, userId));
        }
        return user;
    }

    private void ensureNotSoleAdmin(User user) {
        if (SOLE_ADMIN_USERNAME.equalsIgnoreCase(user.getUsername())
                || ROLE_ADMIN.equalsIgnoreCase(user.getRole())) {
            throw new ForbiddenException(MessageConstants.ERR_AUTH_014);
        }
    }
}
