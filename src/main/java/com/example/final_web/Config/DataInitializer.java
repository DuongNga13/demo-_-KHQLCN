package com.example.final_web.config;

import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.entity.User;
import com.example.final_web.repository.UserDAO;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Khởi tạo dữ liệu hệ thống tối thiểu khi ứng dụng khởi động.
 * Theo đặc tả phân quyền: hệ thống chỉ có duy nhất 1 tài khoản Quản trị viên (admin / admin123).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_DEFAULT_PASSWORD = "admin123";
    public static final String ADMIN_EMAIL = "admin@vju.ac.vn";

    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;

    public DataInitializer(UserDAO userRepository, UserCrudDao userCrudDao) {
        this.userRepository = userRepository;
        this.userCrudDao = userCrudDao;
    }

    @Override
    @Transactional
    public void run(String... args) {
        userRepository.findByUsername(ADMIN_USERNAME).orElseGet(() -> {
            User admin = User.builder()
                    .username(ADMIN_USERNAME)
                    .passwordHash(ADMIN_DEFAULT_PASSWORD)
                    .email(ADMIN_EMAIL)
                    .fullName("Quản trị viên Hệ thống (VJU)")
                    .role("Admin")
                    .identifierCode("AD-001")
                    .department("Ban Giám hiệu - Phòng Quản lý KH&CN")
                    .status("Hoạt động")
                    .isDeleted(Boolean.FALSE)
                    .build();
            return userCrudDao.save(admin);
        });
    }
}
