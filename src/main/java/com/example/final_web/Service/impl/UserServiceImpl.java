package com.example.final_web.service.impl;
import com.example.final_web.dao.UserCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;
import com.example.final_web.entity.User;
import com.example.final_web.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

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
        return PageResponse.of(usersPage, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Integer userId) {
        if (userId == null) {
            throw new ResourceNotFoundException("ID người dùng không được để trống.");
        }
        User user = userCrudDao.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException("Người dùng với ID " + userId + " đã bị xóa khỏi hệ thống.");
        }
        return User.toDTO(user);
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException(MessageConstants.ERR_AUTH_003 + " (Tên đăng nhập '" + request.getUsername() + "' đã tồn tại)");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(MessageConstants.ERR_AUTH_004 + " (Email '" + request.getEmail() + "' đã tồn tại)");
        }

        User user = User.toEntity(request);
        user.setIsDeleted(Boolean.FALSE);
        User saved = userCrudDao.save(user);
        return User.toDTO(saved);
    }

    @Override
    public UserResponseDTO updateUser(Integer userId, UserRequestDTO request) {
        if (userId == null) {
            throw new ResourceNotFoundException("ID người dùng không được để trống.");
        }
        User user = userCrudDao.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException("Người dùng với ID " + userId + " đã bị xóa, không thể cập nhật.");
        }

        // Check if updating username/email conflicts with another user
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new DuplicateResourceException(MessageConstants.ERR_AUTH_003 + " (Tên đăng nhập '" + request.getUsername() + "' đã được sử dụng)");
            }
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException(MessageConstants.ERR_AUTH_004 + " (Email '" + request.getEmail() + "' đã được sử dụng)");
            }
        }

        User.updateEntity(user, request);
        User updated = userCrudDao.save(user);
        return User.toDTO(updated);
    }

    @Override
    public void deleteUser(Integer userId) {
        if (userId == null) {
            throw new ResourceNotFoundException("ID người dùng không được để trống.");
        }
        User user = userCrudDao.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException("Người dùng với ID " + userId + " đã bị xóa trước đó.");
        }

        // Soft Delete (Xóa mềm)
        user.setIsDeleted(Boolean.TRUE);
        user.setStatus("Đã xóa");
        userCrudDao.save(user);
    }

    @Override
    public UserResponseDTO changeStatus(Integer userId, String status) {
        if (userId == null) {
            throw new ResourceNotFoundException("ID người dùng không được để trống.");
        }
        User user = userCrudDao.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException("Người dùng với ID " + userId + " đã bị xóa, không thể đổi trạng thái.");
        }

        user.setStatus(status);
        return User.toDTO(userCrudDao.save(user));
    }
}
