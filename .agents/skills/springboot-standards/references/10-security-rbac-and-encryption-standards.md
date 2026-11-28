# 12. Chuẩn Mực Bảo Mật, Phân Quyền (RBAC) & Mã Hóa Dữ Liệu

Tài liệu này định nghĩa kiến trúc bảo mật toàn diện cho hệ thống Spring Boot: Phân quyền vai trò (Role-Based Access Control), Bảo vệ Endpoint với Method Security, Mã hóa dữ liệu lưu trữ (AES-256) và Băm mật khẩu (BCrypt).

---

## 1. Kiến Trúc Phân Quyền RBAC (Role-Based Access Control)

### 1.1. Nguyên Tắc Phân Quyền Đa Tầng
1. **Phân tách Rõ Ràng giữa Role và Authority**:
   - **Role (Vai trò)**: Đại diện cho nhóm người dùng trong tổ chức (`ADMIN`, `LECTURER`, `STUDENT`). Trong Spring Security, Role nội bộ có tiền tố `ROLE_`.
   - **Authority / Permission (Quyền hạn)**: Đại diện cho hành động kỹ thuật cụ thể (`READ`, `WRITE`, `UPDATE`, `DELETE`, `APPROVE`).
2. **Khai báo Quyền hạn qua Hằng số Tập trung (`RoleConstants`)**:
   - Tuyệt đối cấm viết chuỗi hardcode phân tán `"hasRole('ADMIN')"` rải rác.
   - Tập trung định nghĩa tại `RoleConstants.java` trong package `common`.
3. **Bảo Vệ Tại Interface Tầng REST & Service**:
   - Đặt `@PreAuthorize` trên các phương thức của Interface REST Controller hoặc Service.
   - Nhờ vậy, ngay cả khi gọi nội bộ hay qua API, quy tắc bảo mật vẫn được thực thi nghiêm ngặt.

### 1.2. Bảng Phân Quyền Ma Trận Mẫu (Matrix RBAC)

| Endpoint / Hành động | ADMIN | LECTURER | STUDENT | SpEL Expression Chuẩn (`RoleConstants`) |
| :--- | :---: | :---: | :---: | :--- |
| Tạo / Cập nhật khóa học | ✅ | ✅ | ❌ | `HAS_ANY_ADMIN_LECTURER` |
| Xóa khóa học | ✅ | ❌ | ❌ | `HAS_ROLE_ADMIN` |
| Xem chi tiết / Tìm kiếm khóa học | ✅ | ✅ | ✅ | `HAS_ANY_AUTHENTICATED_ROLE` |
| Upload / Thêm mới tài liệu | ✅ | ✅ | ❌ | `HAS_ANY_ADMIN_LECTURER` |
| Tải / Xem tài liệu | ✅ | ✅ | ✅ | `HAS_ANY_AUTHENTICATED_ROLE` |
| Đếm số lượng bản ghi (`/count`) | ✅ | ✅ | ❌ | `HAS_ANY_ADMIN_LECTURER` |
| Quản lý sinh viên (Thêm/Sửa/Xóa) | ✅ | ❌ | ❌ | `HAS_ROLE_ADMIN` |

### 1.3. Áp Dụng `@PreAuthorize` Chuẩn Hóa
```java
// Khai báo trên REST Interface
@RestController
@RequestMapping("/api/v1/courses")
public interface CourseRest {

    @PostMapping("/add")
    @PreAuthorize(RoleConstants.HAS_ANY_ADMIN_LECTURER)
    ResponseEntity<Map<String, String>> addCourse(@Valid @RequestBody CourseRequestDTO requestDTO);

    @PostMapping("/delete")
    @PreAuthorize(RoleConstants.HAS_ROLE_ADMIN)
    ResponseEntity<Map<String, String>> deleteCourse(@RequestBody Map<String, Integer> requestMap);

    @GetMapping("/getAll")
    @PreAuthorize(RoleConstants.HAS_ANY_AUTHENTICATED_ROLE)
    ResponseEntity<List<Course>> getAllCourses();
}
```

---

## 2. Tiêu Chuẩn Mã Hóa Dữ Liệu (Encryption & Hashing)

### 2.1. Phân Biệt Hai Nhóm Mã Hóa
1. **Mã hóa Một Chiều (One-way Hashing - Dùng cho Mật khẩu)**:
   - Sử dụng `BCryptPasswordEncoder` (thuật toán Blowfish) với salt tự sinh ngẫu nhiên cho từng mật khẩu.
   - Không thể giải mã ngược. Xác thực thông qua phương thức `passwordEncoder.matches(rawPassword, encodedPassword)`.
2. **Mã hóa Hai Chiều (Two-way Symmetric Encryption - Dùng cho Dữ liệu Nhạy Cảm)**:
   - Dùng cho thông tin định danh cá nhân, số CMND/CCCD, mã số thẻ, token, payload file bí mật.
   - Bắt buộc dùng thuật toán đối xứng tiêu chuẩn: **AES-256-GCM** (khuyến nghị có tag bảo toàn toàn vẹn) hoặc **AES-256-CBC** với `PBKDF2WithHmacSHA256` key derivation.
   - Mỗi lần mã hóa **BẮT BUỘC phát sinh một Initialization Vector (IV) ngẫu nhiên mới** để chống lại tấn công Replay và Phân tích tần suất.

---

## 3. Tự Động Hóa Mã Hóa Trong Cơ Sở Dữ Liệu (JPA AttributeConverter)

Để tự động mã hóa dữ liệu nhạy cảm trước khi lưu vào MySQL/PostgreSQL và tự động giải mã khi Java đọc lên Entity, sử dụng cơ chế `AttributeConverter`:

```java
package com.company.project.common.converter;

import com.company.project.util.AESUtil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;

@Slf4j
@Converter
public class AesEncryptConverter implements AttributeConverter<String, String> {

    private static final String SYSTEM_SECRET = "EnterpriseSecretMasterKey2026!#$";
    private static final String SYSTEM_SALT = "CourseManagementSystemSaltKey";

    private final SecretKey secretKey;

    public AesEncryptConverter() {
        try {
            this.secretKey = AESUtil.getKeyFromPassword(SYSTEM_SECRET, SYSTEM_SALT);
        } catch (Exception e) {
            log.error("Failed to initialize AES SecretKey: ", e);
            throw new IllegalStateException("AES Converter initialization error", e);
        }
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null || attribute.trim().isEmpty()) {
            return attribute;
        }
        try {
            // Tự động sinh IV ngẫu nhiên và lưu [IV + CipherText]
            return AESUtil.encryptStringWithIv(attribute, secretKey);
        } catch (Exception e) {
            log.error("Encryption error for attribute: ", e);
            throw new RuntimeException("Data encryption failed", e);
        }
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return dbData;
        }
        try {
            return AESUtil.decryptStringWithIv(dbData, secretKey);
        } catch (Exception e) {
            log.error("Decryption error for data: ", e);
            throw new RuntimeException("Data decryption failed", e);
        }
    }
}
```

### Sử Dụng Trực Tiếp Trên Entity:
```java
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String fullName;

    // Dữ liệu nhạy cảm được tự động mã hóa AES khi lưu xuống DB
    @Convert(converter = AesEncryptConverter.class)
    @Column(name = "identification_number")
    private String idCardNumber;
}
```

---

## 4. Danh Sách Kiểm Tra Bảo Mật (Security Checklist Trước Khi Release)

- [x] Đã tắt CSRF vì API hoạt động ở chế độ Stateless REST Token.
- [x] Đã bật CORS cấu hình tường minh, không mở wildcard nguy hiểm trên môi trường Production.
- [x] Đã bật `@EnableMethodSecurity(prePostEnabled = true)` trên lớp `SecurityConfig`.
- [x] 100% các endpoint nhạy cảm (thêm, sửa, xóa, quản trị) đều có `@PreAuthorize` bảo vệ.
- [x] Sử dụng `SecurityUtil.getCurrentUsername()` để ghi nhận `createdBy` / `lastModifiedBy` trong audit log.
- [x] Mật khẩu được băm bằng `BCryptPasswordEncoder` (tuyệt đối không dùng MD5, SHA-1).
- [x] Dữ liệu nhạy cảm được mã hóa AES-256 kèm IV ngẫu nhiên.


---

## 5. Quản lý Cấu hình Đa môi trường & Type-Safe Properties

### 5.1. Phân tách file cấu hình môi trường:
```text
src/main/resources/
├── application.yml         # Cấu hình chung cơ sở (tên app, profile mặc định)
├── application-dev.yml     # Môi trường dev (verbose log, H2/Local DB)
├── application-staging.yml # Môi trường test
└── application-prod.yml    # Môi trường production (Bảo mật cao, tắt debug, pool tối ưu)
```

### 5.2. Quy tắc Externalized Configuration:
**TUYỆT ĐỐI KHÔNG commit mật khẩu hoặc khóa bí mật vào Git.** Sử dụng biến môi trường kèm giá trị fallback an toàn cho môi trường dev:
```yaml
app:
  jwt:
    secret: ${JWT_SECRET:LocalDevelopmentSecretKeyWithAtLeast256BitsLengthForTesting1234567890}
    expiration-ms: ${JWT_EXPIRATION_MS:86400000}
```

### 5.3. Gom nhóm cấu hình Type-Safe `@ConfigurationProperties`:
Tránh dùng `@Value` rải rác:
```java
@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {
    @NotBlank(message = "JWT Secret must not be blank")
    private String secret;

    @Positive(message = "JWT Expiration must be positive")
    private long expirationMs;
}
```
