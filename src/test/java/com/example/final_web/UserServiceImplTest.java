package com.example.final_web;

import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.exception.ForbiddenException;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;
import com.example.final_web.entity.User;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.service.impl.AuthServiceImpl;
import com.example.final_web.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDAO userRepository;

    @Mock
    private UserCrudDao userCrudDao;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, userCrudDao);
    }

    @Test
    void createSecondAdminThrowsForbidden() {
        UserRequestDTO req = UserRequestDTO.builder()
                .username("admin2")
                .email("admin2@vju.ac.vn")
                .fullName("Admin 2")
                .role("Admin")
                .build();

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> userService.createUser(req));
        assertEquals(MessageConstants.ERR_AUTH_013, ex.getMessage());
    }

    @Test
    void deleteSoleAdminThrowsForbidden() {
        User admin = User.builder()
                .userId(1)
                .username("admin")
                .role("Admin")
                .status(AuthServiceImpl.STATUS_ACTIVE)
                .isDeleted(Boolean.FALSE)
                .build();

        when(userCrudDao.findById(1)).thenReturn(Optional.of(admin));

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> userService.deleteUser(1));
        assertEquals(MessageConstants.ERR_AUTH_014, ex.getMessage());
    }

    @Test
    void lockSoleAdminThrowsForbidden() {
        User admin = User.builder()
                .userId(1)
                .username("admin")
                .role("Admin")
                .status(AuthServiceImpl.STATUS_ACTIVE)
                .isDeleted(Boolean.FALSE)
                .build();

        when(userCrudDao.findById(1)).thenReturn(Optional.of(admin));

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> userService.changeStatus(1, "Tạm khóa"));
        assertEquals(MessageConstants.ERR_AUTH_014, ex.getMessage());
    }

    @Test
    void approvePendingLecturerUpdatesStatusToActive() {
        User pendingLecturer = User.builder()
                .userId(5)
                .username("gv.canhan")
                .email("gv.canhan@gmail.com")
                .fullName("GV Cá Nhân")
                .role("Lecturer")
                .status(AuthServiceImpl.STATUS_PENDING)
                .isDeleted(Boolean.FALSE)
                .build();

        when(userCrudDao.findById(5)).thenReturn(Optional.of(pendingLecturer));
        when(userCrudDao.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDTO res = userService.approveLecturer(5);
        assertEquals(AuthServiceImpl.STATUS_ACTIVE, res.getStatus());
    }

    @Test
    void rejectPendingLecturerUpdatesStatusToRejected() {
        User pendingLecturer = User.builder()
                .userId(6)
                .username("gv.test")
                .email("gv.test@gmail.com")
                .fullName("GV Test")
                .role("Lecturer")
                .status(AuthServiceImpl.STATUS_PENDING)
                .isDeleted(Boolean.FALSE)
                .build();

        when(userCrudDao.findById(6)).thenReturn(Optional.of(pendingLecturer));
        when(userCrudDao.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDTO res = userService.rejectLecturer(6);
        assertEquals(AuthServiceImpl.STATUS_REJECTED, res.getStatus());
    }
}
