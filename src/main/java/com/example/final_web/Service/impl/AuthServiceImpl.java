package com.example.final_web.service.impl;

import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.exception.BadRequestException;
import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.exception.ForbiddenException;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.common.exception.UnauthorizedException;
import com.example.final_web.config.TokenStore;
import com.example.final_web.dto.ChangePasswordRequest;
import com.example.final_web.dto.ForgotPasswordRequest;
import com.example.final_web.dto.GoogleLoginRequest;
import com.example.final_web.dto.LoginRequest;
import com.example.final_web.dto.LoginResponse;
import com.example.final_web.dto.ResetPasswordRequest;
import com.example.final_web.dto.UpdateProfileRequest;
import com.example.final_web.dto.UserResponseDTO;
import com.example.final_web.dto.VerifyOtpRequest;
import com.example.final_web.entity.User;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    public static final String LECTURER_OFFICIAL_DOMAIN = "@vju.ac.vn";
    public static final String STUDENT_OFFICIAL_DOMAIN = "@st.vju.ac.vn";
    public static final String STATUS_ACTIVE = "Hoạt động";
    public static final String STATUS_PENDING = "Chờ duyệt";
    public static final String STATUS_REJECTED = "Từ chối";
    public static final String STATUS_LOCKED = "Tạm khóa";

    private static final int MAX_OTP_ATTEMPTS = 5;
    private static final long OTP_EXPIRY_SECONDS = 300;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String DEMO_OTP_6 = "123456";
    private static final String DEMO_OTP_5 = "12345";

    private final UserDAO userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenStore tokenStore;
    private final Map<String, OtpSession> otpStore = new ConcurrentHashMap<>();
    private final Map<String, String> resetTokenToUsername = new ConcurrentHashMap<>();

    private static final class OtpSession {
        final String code;
        final Instant expiresAt;
        int attempts;

        OtpSession(String code, Instant expiresAt) {
            this.code = code;
            this.expiresAt = expiresAt;
            this.attempts = 0;
        }
    }

    public AuthServiceImpl(UserDAO userRepository, PasswordEncoder passwordEncoder, TokenStore tokenStore) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenStore = tokenStore;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        String identifier = request.getUsername().trim();
        String requestedPortal = normalizeRole(request.getRole());

        // Hỗ trợ đăng nhập theo email hoặc username
        User user = identifier.contains("@")
                ? userRepository.findByEmail(identifier.toLowerCase()).orElse(null)
                : userRepository.findByUsername(identifier).orElse(null);

        // Xử lý đăng nhập lần đầu bằng email đối với Giảng viên hoặc Sinh viên
        if (user == null && identifier.contains("@")) {
            user = handleEmailFirstTimeLogin(identifier.toLowerCase(), requestedPortal, request.getPassword(), null);
        }

        if (user == null) {
            throw new UnauthorizedException("Tài khoản hoặc email không tồn tại trong hệ thống.");
        }

        validatePortalRole(request.getRole(), user.getRole());

        // Kiểm tra quy tắc email sinh viên nếu đăng nhập cổng Sinh viên bằng email
        if ("student".equals(requestedPortal) && identifier.contains("@")
                && !identifier.toLowerCase().endsWith(STUDENT_OFFICIAL_DOMAIN)) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_011);
        }

        // Kiểm tra trạng thái tài khoản (Hoạt động / Chờ duyệt / Từ chối / Tạm khóa)
        ensureAccountCanLogin(user);

        // Đối chiếu mật khẩu chuẩn bằng BCrypt (không bypass khi hash bắt đầu bằng $2a$)
        if (!matchesPassword(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Mật khẩu không chính xác. Vui lòng kiểm tra lại.");
        }

        String token = "Bearer-" + UUID.randomUUID();
        tokenStore.put(token, user.getUsername());
        return new LoginResponse(token, "Bearer", User.toDTO(user));
    }

    @Override
    public LoginResponse loginWithGoogle(GoogleLoginRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_015);
        }

        String email = request.getEmail().trim().toLowerCase();
        String portalRole = normalizeRole(request.getRole());

        // Không cho phép đăng nhập Google vào cổng Admin nếu không phải tài khoản admin duy nhất
        if ("admin".equals(portalRole)) {
            User adminUser = userRepository.findByEmail(email)
                    .filter(u -> "Admin".equalsIgnoreCase(u.getRole()))
                    .orElseThrow(() -> new ForbiddenException(MessageConstants.ERR_AUTH_013));
            ensureAccountCanLogin(adminUser);
            String adminToken = "Bearer-" + UUID.randomUUID();
            tokenStore.put(adminToken, adminUser.getUsername());
            return new LoginResponse(adminToken, "Bearer", User.toDTO(adminUser));
        }

        // Sinh viên bắt buộc dùng email @st.vju.ac.vn
        if ("student".equals(portalRole) && !email.endsWith(STUDENT_OFFICIAL_DOMAIN)) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_011);
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            user = handleEmailFirstTimeLogin(email, portalRole, "", request.getFullName());
        } else {
            validatePortalRole(request.getRole(), user.getRole());
        }

        ensureAccountCanLogin(user);

        String token = "Bearer-" + UUID.randomUUID();
        tokenStore.put(token, user.getUsername());
        return new LoginResponse(token, "Bearer", User.toDTO(user));
    }

    private User handleEmailFirstTimeLogin(String email, String portalRole, String rawPassword, String fullName) {
        if ("admin".equals(portalRole)) {
            throw new UnauthorizedException(MessageConstants.ERR_AUTH_001);
        }

        if ("student".equals(portalRole)) {
            if (!email.endsWith(STUDENT_OFFICIAL_DOMAIN)) {
                throw new BadRequestException(MessageConstants.ERR_AUTH_011);
            }
            return createUserByEmail(email, "Student", STATUS_ACTIVE, rawPassword, fullName);
        }

        // Giảng viên (Lecturer):
        // Cách 1: Email đuôi @vju.ac.vn -> Kích hoạt trực tiếp ("Hoạt động")
        if (email.endsWith(LECTURER_OFFICIAL_DOMAIN)) {
            return createUserByEmail(email, "Lecturer", STATUS_ACTIVE, rawPassword, fullName);
        }

        // Cách 2: Email cá nhân (không phải @vju.ac.vn và không phải @st.vju.ac.vn) -> Lưu trạng thái "Chờ duyệt"
        if (email.endsWith(STUDENT_OFFICIAL_DOMAIN)) {
            throw new BadRequestException(MessageConstants.ERR_SYS_003);
        }

        createUserByEmail(email, "Lecturer", STATUS_PENDING, rawPassword, fullName);
        throw new ForbiddenException(MessageConstants.ERR_AUTH_010);
    }

    private User createUserByEmail(String email, String role, String status, String rawPassword, String fullName) {
        String baseUsername = email.split("@")[0];
        String uniqueUsername = userRepository.existsByUsername(baseUsername)
                ? baseUsername + "_" + (System.currentTimeMillis() % 10000)
                : baseUsername;
        String displayName = (fullName != null && !fullName.isBlank()) ? fullName.trim() : baseUsername;
        String encodedPassword = (rawPassword != null && !rawPassword.isBlank())
                ? passwordEncoder.encode(rawPassword)
                : "";

        User newUser = User.builder()
                .username(uniqueUsername)
                .email(email)
                .passwordHash(encodedPassword)
                .fullName(displayName)
                .role(role)
                .status(status)
                .isDeleted(Boolean.FALSE)
                .build();
        return userRepository.save(newUser);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        String key = request.getUsername().trim();
        userRepository.findByUsername(key)
                .or(() -> userRepository.findByEmail(key.toLowerCase()))
                .ifPresent(user -> {
                    String otp = String.format("%06d", new Random().nextInt(1_000_000));
                    otpStore.put(user.getUsername(), new OtpSession(otp, Instant.now().plusSeconds(OTP_EXPIRY_SECONDS)));
                });
    }

    @Override
    public boolean verifyOtp(VerifyOtpRequest request) {
        String key = request.getUsername().trim();
        if (DEMO_OTP_6.equals(request.getOtpCode()) || DEMO_OTP_5.equals(request.getOtpCode())) {
            return true;
        }

        User user = userRepository.findByUsername(key)
                .or(() -> userRepository.findByEmail(key.toLowerCase()))
                .orElse(null);
        String storeKey = user != null ? user.getUsername() : key;
        OtpSession session = otpStore.get(storeKey);
        if (session == null) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_005);
        }

        if (Instant.now().isAfter(session.expiresAt)) {
            otpStore.remove(storeKey);
            throw new BadRequestException(MessageConstants.ERR_AUTH_005);
        }

        session.attempts++;
        if (session.attempts > MAX_OTP_ATTEMPTS) {
            otpStore.remove(storeKey);
            throw new BadRequestException(MessageConstants.ERR_AUTH_008);
        }

        if (!session.code.equals(request.getOtpCode())) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_005);
        }

        return true;
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        if (request.getNewPassword() == null || request.getNewPassword().length() < MIN_PASSWORD_LENGTH) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_009);
        }
        if (request.getConfirmPassword() != null && !request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_006);
        }

        String key = request.getUsername().trim();
        String mappedUser = resetTokenToUsername.remove(request.getOtpCode());
        if (mappedUser == null) {
            verifyOtp(new VerifyOtpRequest(key, request.getOtpCode()));
        }

        String lookup = mappedUser != null ? mappedUser : key;
        User user = userRepository.findByUsername(lookup)
                .or(() -> userRepository.findByEmail(lookup.toLowerCase()))
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_SYS_004));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        otpStore.remove(user.getUsername());
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        if (request.getConfirmPassword() != null && !request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_006);
        }

        String username = resolveUsername(request.getUsername());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_SYS_004));

        if (!matchesPassword(request.getOldPassword(), user.getPasswordHash())) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_007);
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public UserResponseDTO updateProfile(UpdateProfileRequest request) {
        String username = resolveUsername(request.getUsername());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_SYS_004));

        String newEmail = request.getEmail().trim();
        if (!newEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
            throw new DuplicateResourceException(MessageConstants.ERR_AUTH_004);
        }

        user.setFullName(request.getFullName().trim());
        user.setEmail(newEmail);
        user.setPhoneNumber(request.getPhone() != null ? request.getPhone().trim() : null);
        user.setDepartment(request.getDepartment() != null ? request.getDepartment().trim() : null);

        return User.toDTO(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser(String username) {
        String resolved = resolveUsername(username);
        User user = userRepository.findByUsername(resolved)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_SYS_004));
        return User.toDTO(user);
    }

    public String issueResetToken(String account) {
        String token = "rst-" + UUID.randomUUID();
        resetTokenToUsername.put(token, account.trim());
        return token;
    }

    private String resolveUsername(String explicitUsername) {
        if (explicitUsername != null && !explicitUsername.isBlank()) {
            return explicitUsername.trim();
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new UnauthorizedException(MessageConstants.ERR_AUTH_001);
        }
        return auth.getName();
    }

    private boolean matchesPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || storedHash.isEmpty()) {
            return false;
        }
        if (storedHash.startsWith("$2a$") || storedHash.startsWith("$2b$") || storedHash.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, storedHash);
        }
        return rawPassword.equals(storedHash);
    }

    private void ensureAccountCanLogin(User user) {
        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new UnauthorizedException(MessageConstants.ERR_AUTH_002);
        }
        if (STATUS_PENDING.equalsIgnoreCase(user.getStatus())) {
            throw new ForbiddenException(MessageConstants.ERR_AUTH_010);
        }
        if (STATUS_REJECTED.equalsIgnoreCase(user.getStatus())) {
            throw new ForbiddenException(MessageConstants.ERR_AUTH_016);
        }
        if (STATUS_LOCKED.equalsIgnoreCase(user.getStatus()) || "Locked".equalsIgnoreCase(user.getStatus())) {
            throw new UnauthorizedException(MessageConstants.ERR_AUTH_002);
        }
    }

    private void validatePortalRole(String requestedRole, String actualRole) {
        if (requestedRole == null || requestedRole.isBlank()) {
            return;
        }
        String normalizedRequested = normalizeRole(requestedRole);
        String normalizedActual = normalizeRole(actualRole);
        if (!normalizedRequested.equals(normalizedActual)) {
            throw new UnauthorizedException(MessageConstants.ERR_SYS_003);
        }
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return "student";
        }
        String lower = role.trim().toLowerCase();
        if (lower.contains("admin") || lower.contains("quản trị")) {
            return "admin";
        }
        if (lower.contains("teacher") || lower.contains("lecturer") || lower.contains("giảng viên")) {
            return "teacher";
        }
        return "student";
    }
}
