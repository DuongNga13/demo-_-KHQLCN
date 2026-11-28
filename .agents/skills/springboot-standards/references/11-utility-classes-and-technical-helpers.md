# 11. Chuẩn Hóa Lớp Tiện Ích Kỹ Thuật (Utility Classes & Technical Helpers)

Tài liệu này định nghĩa toàn bộ nguyên tắc thiết kế, chuẩn mực kỹ thuật và các thư viện tiện ích cốt lõi dùng cho các dự án Spring Boot Enterprise.

---

## 1. 5 Nguyên Tắc Thiết Kế Vàng Của Utility Class

1. **Tuyệt đối không khởi tạo (Non-instantiable)**:
   - Khai báo class là `public final class`.
   - Bắt buộc có `private` constructor ném ra ngoại lệ `UnsupportedOperationException("Utility class cannot be instantiated")`.
   - Ngăn chặn triệt để việc khởi tạo qua từ khóa `new` hoặc qua Reflection.

2. **Thuần túy hàm tĩnh (Pure Static & Stateless)**:
   - 100% phương thức là `public static`.
   - Không chứa thuộc tính thể hiện (instance fields), không lưu trạng thái (Stateless), hoàn toàn thread-safe.
   - Không đánh dấu `@Component`, `@Service` hay biến utility thành Spring Bean (trừ khi cần nạp configuration properties chuyên biệt).

3. **Tách biệt tuyệt đối logic nghiệp vụ (Zero Business Logic)**:
   - Utility chỉ giải quyết các bài toán hạ tầng kỹ thuật: chuỗi, thời gian, mã hóa byte, kiểm tra file, bảo mật ngữ cảnh.
   - Không gọi database, không gọi DAO, không chứa quy tắc nghiệp vụ khách hàng (Business rules). Nghiệp vụ phải nằm ở tầng Service.

4. **Xử lý phòng thủ với Null (Defensive Null-Safety)**:
   - Mọi hàm nhận đầu vào đều phải kiểm tra `null` an toàn.
   - Trả về giá trị mặc định hợp lý (chuỗi rỗng `""`, `0L`, `false`, `Optional.empty()`) thay vì để văng `NullPointerException`.

5. **Áp dụng ngay tại những nơi phát sinh nhu cầu (Immediate Application)**:
   - Khi đã có class tiện ích, mọi Service, Controller, Entity phải tái sử dụng triệt để, cấm tự viết code xử lý phân tán rải rác.

---

## 2. Danh Mục Các Utility Cốt Lõi

```
com.company.project.util/
├── AESUtil.java          # Mã hóa/giải mã đối xứng AES-256 (CBC, GCM), PBKDF2, IV, File stream
├── DateTimeUtil.java     # Định dạng ngày giờ, parse chuỗi, chuyển đổi Epoch milliseconds, múi giờ
├── FileUtil.java         # Chống tấn công Path Traversal, kiểm tra đuôi mở rộng, format dung lượng
├── StringUtil.java       # Che mờ dữ liệu nhạy cảm (masking), chuyển đổi URL slug tiếng Việt, validate
└── SecurityUtil.java     # Lấy Current User, Role, Authentication từ Spring Security Context
```

---

## 3. Chi Tiết Từng Utility & Hướng Dẫn Sử Dụng

### 3.1. `AESUtil` - Mã hóa & Giải mã Chuẩn Enterprise
Cung cấp khả năng bảo vệ dữ liệu nhạy cảm ở trạng thái nghỉ (Data at Rest) theo chuẩn viện mật mã:
- **Thuật toán mặc định**: `AES/CBC/PKCS5Padding` (16-byte IV) hoặc `AES/GCM/NoPadding` (12-byte IV có 128-bit Authentication Tag).
- **Phát sinh khóa từ mật khẩu**: Dùng thuật toán chuẩn công nghiệp `PBKDF2WithHmacSHA256` với 65,536 vòng lặp (Iterations) và Salt chống tấn công Rainbow Table.
- **Tự động đóng gói IV**: Hàm `encryptStringWithIv(text, key)` tự sinh `SecureRandom` IV 16 bytes, ghép đầu chuỗi mã hóa và mã hóa Base64 an toàn.

**Ví dụ sử dụng trong Service / Converter JPA:**
```java
// Mã hóa tự động kèm IV ngẫu nhiên
SecretKey key = AESUtil.getKeyFromPassword("MasterSecretPassword123!", "SystemSalt456");
String cipherText = AESUtil.encryptStringWithIv("Dữ liệu bí mật của khách hàng", key);

// Giải mã
String plainText = AESUtil.decryptStringWithIv(cipherText, key);
```

---

### 3.2. `DateTimeUtil` - Xử lý Ngày Giờ Chuẩn Hóa
- Chuẩn hóa các định dạng ngày giờ phổ biến: `yyyy-MM-dd HH:mm:ss`, `yyyy-MM-dd`, ISO-8601.
- Chuyển đổi hai chiều giữa `LocalDateTime` và Epoch Milliseconds (phục vụ lưu trữ timestamp chuẩn).

**Ví dụ sử dụng:**
```java
// Chuyển LocalDateTime thành Epoch Millis để phản hồi JSON hoặc lưu cache
long timestamp = DateTimeUtil.toEpochMillis(LocalDateTime.now());

// Parse chuỗi đầu vào từ client an toàn
LocalDateTime parsedDate = DateTimeUtil.parse("2026-11-07 14:30:00", DateTimeUtil.DEFAULT_DATETIME_PATTERN);
```

---

### 3.3. `FileUtil` - Vệ Sinh & Phòng Vệ File Upload
- **Chống Path Traversal**: Hàm `sanitizeFileName(fileName)` loại bỏ toàn bộ chuỗi nguy hiểm như `../`, `..\`, `/etc/passwd`, thay thế các ký tự lạ bằng dấu gạch dưới `_`.
- **Kiểm tra ký tự hợp lệ**: Hàm `checkFileNameSpecialChar(fileName)` chỉ cho phép `[a-zA-Z0-9_.-]`.
- **Trích xuất định dạng**: `getFileExtension(fileName)` luôn trả về chữ thường (lowercase) an toàn.
- **Hiển thị dung lượng**: `formatFileSize(bytes)` hiển thị dạng người đọc được (`"1.5 MB"`, `"250 KB"`).

**Ví dụ sử dụng trong Document Service:**
```java
String safeName = FileUtil.sanitizeFileName(multipartFile.getOriginalFilename());
String extension = FileUtil.getFileExtension(safeName);

if (!List.of("pdf", "docx", "png", "jpg").contains(extension)) {
    throw new ValidationException(MessageConstants.INVALID_FILE_TYPE);
}
```

---

### 3.4. `StringUtil` - Thao Tác Chuỗi & Che Mờ Dữ Liệu Nhạy Cảm (Masking)
- **Masking nhạy cảm**: Hàm `maskSensitive(input, startVisible, endVisible)` che mờ dữ liệu như số thẻ tín dụng, email, token, mật khẩu, CCCD.
- **Tạo SEO Slug**: Hàm `toSlug(text)` xử lý hoàn hảo tiếng Việt có dấu (`Đại học Bách Khoa` ➔ `dai-hoc-bach-khoa`).

**Ví dụ sử dụng:**
```java
// Che mờ Token bảo mật khi in log
String maskedToken = StringUtil.maskSensitive(userToken, 4, 4); // "eyJh**********9abc"
logger.info("Processing request with token: {}", maskedToken);
```

---

### 3.5. `SecurityUtil` - Truy Xuất Ngữ Cảnh Bảo Mật (SecurityContext)
Giải quyết bài toán lấy thông tin người dùng đang đăng nhập mà không cần truyền đối tượng `Principal` rải rác:
- `getCurrentUsername()`: Trả về `Optional<String>` chứa username người dùng (tự động loại bỏ `"anonymousUser"`).
- `getCurrentUserRoles()`: Trả về danh sách roles không kèm tiền tố `ROLE_`.
- `hasRole(role)` / `hasAnyRole(roles...)`: Kiểm tra quyền hiện tại của người dùng.

**Ví dụ sử dụng trong Service / BaseAuditEntity:**
```java
// Tự động gán người tạo bản ghi
String currentOperator = SecurityUtil.getCurrentUsername().orElse("SYSTEM");
entity.setCreatedBy(currentOperator);

// Kiểm tra quyền xử lý nâng cao trong Service
if (!SecurityUtil.hasRole("ADMIN")) {
    throw new ValidationException(MessageConstants.ACCESS_DENIED);
}
```
