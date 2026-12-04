package com.example.final_web;

import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.exception.BadRequestException;
import com.example.final_web.common.exception.ForbiddenException;
import com.example.final_web.common.exception.UnauthorizedException;
import com.example.final_web.dto.GoogleLoginRequest;
import com.example.final_web.dto.LoginRequest;
import com.example.final_web.dto.LoginResponse;
import com.example.final_web.entity.User;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserDAO userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder);
    }

    @Test
    void adminLoginSuccess() {
        User admin = User.builder()
                .userId(1)
                .username("admin")
                .email("admin@vju.ac.vn")
                .passwordHash("admin123")
                .fullName("Quản trị viên")
                .role("Admin")
                .status(AuthServiceImpl.STATUS_ACTIVE)
                .isDeleted(Boolean.FALSE)
                .build();

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        LoginRequest req = new LoginRequest("admin", "admin123", "Admin");
        LoginResponse res = authService.login(req);

        assertNotNull(res.getToken());
        assertEquals("Admin", res.getUser().getRole());
        assertEquals("admin", res.getUser().getUsername());
    }

    @Test
    void adminLoginWrongPasswordThrowsUnauthorized() {
        User admin = User.builder()
                .userId(1)
                .username("admin")
                .passwordHash("admin123")
                .role("Admin")
                .status(AuthServiceImpl.STATUS_ACTIVE)
                .isDeleted(Boolean.FALSE)
                .build();

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        LoginRequest req = new LoginRequest("admin", "wrongpass", "Admin");
        UnauthorizedException ex = assertThrows(UnauthorizedException.class, () -> authService.login(req));
        assertEquals(MessageConstants.ERR_AUTH_001, ex.getMessage());
    }

    @Test
    void bcryptWrongPasswordThrowsUnauthorized() {
        User lecturer = User.builder()
                .userId(2)
                .username("teacher")
                .email("teacher@vju.ac.vn")
                .passwordHash(passwordEncoder.encode("123456"))
                .role("Lecturer")
                .status(AuthServiceImpl.STATUS_ACTIVE)
                .isDeleted(Boolean.FALSE)
                .build();

        when(userRepository.findByUsername("teacher")).thenReturn(Optional.of(lecturer));

        LoginRequest req = new LoginRequest("teacher", "wrongpass", "Lecturer");
        UnauthorizedException ex = assertThrows(UnauthorizedException.class, () -> authService.login(req));
        assertEquals(MessageConstants.ERR_AUTH_001, ex.getMessage());
    }

    @Test
    void lecturerLoginWithOfficialVjuEmailAutoActivates() {
        when(userRepository.findByEmail("huong.tt@vju.ac.vn")).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("huong.tt")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(10);
            return u;
        });

        GoogleLoginRequest req = GoogleLoginRequest.builder()
                .email("huong.tt@vju.ac.vn")
                .role("Lecturer")
                .fullName("PGS. TS. Trần Thu Hương")
                .build();

        LoginResponse res = authService.loginWithGoogle(req);

        assertEquals("Lecturer", res.getUser().getRole());
        assertEquals(AuthServiceImpl.STATUS_ACTIVE, res.getUser().getStatus());
    }

    @Test
    void lecturerLoginWithPersonalEmailCreatesPendingAndThrowsForbidden() {
        when(userRepository.findByEmail("gv.canhan@gmail.com")).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("gv.canhan")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(11);
            assertEquals(AuthServiceImpl.STATUS_PENDING, u.getStatus());
            return u;
        });

        GoogleLoginRequest req = GoogleLoginRequest.builder()
                .email("gv.canhan@gmail.com")
                .role("Lecturer")
                .build();

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> authService.loginWithGoogle(req));
        assertEquals(MessageConstants.ERR_AUTH_010, ex.getMessage());
    }

    @Test
    void studentLoginWithOfficialStVjuEmailSucceeds() {
        when(userRepository.findByEmail("21020001@st.vju.ac.vn")).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("21020001")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(20);
            return u;
        });

        GoogleLoginRequest req = GoogleLoginRequest.builder()
                .email("21020001@st.vju.ac.vn")
                .role("Student")
                .fullName("Lê Văn Nam")
                .build();

        LoginResponse res = authService.loginWithGoogle(req);

        assertEquals("Student", res.getUser().getRole());
        assertEquals(AuthServiceImpl.STATUS_ACTIVE, res.getUser().getStatus());
    }

    @Test
    void studentLoginWithInvalidDomainThrowsBadRequest() {
        GoogleLoginRequest req = GoogleLoginRequest.builder()
                .email("sinhvien@gmail.com")
                .role("Student")
                .build();

        BadRequestException ex = assertThrows(BadRequestException.class, () -> authService.loginWithGoogle(req));
        assertEquals(MessageConstants.ERR_AUTH_011, ex.getMessage());
    }
}
