# Quy chuẩn Triệt tiêu Hoàn toàn Hardcode vào Package Common (Zero-Hardcode Protocol)

Tài liệu RAG này là cẩm nang hướng dẫn bắt buộc cho AI Coding Agent và kỹ sư phần mềm nhằm **phát hiện, trích xuất và chuẩn hóa 100% các giá trị chuỗi (String Literals), đường dẫn API, Map keys và thông báo hardcode** trong toàn bộ codebase vào package `common`.

---

## 1. Tôn chỉ Vàng: Nguyên tắc Số 8 (Rule 8: Zero-Hardcode)

> **CẤM TUYỆT ĐỐI**:
> - Không viết chuỗi thông báo trực tiếp khi ném ngoại lệ: `throw new RuntimeException("ID khong duoc de trong")`.
> - Không hardcode Map keys: `map.get("id")`, `Map.of("status", "SUCCESS")`.
> - Không nối chuỗi thủ công bằng toán tử cộng `+` trong thông báo lỗi.
> - Không rải rác đường dẫn API trong từng Controller: `@RequestMapping("/api/courses")`.
>
> **BẮT BUỘC**:
> - Mọi giá trị hằng số phải được khai báo dạng `public static final String` tại `common.MessageConstants` hoặc `common.ApiConstants`.
> - Mọi thông báo có biến số bắt buộc dùng `String.format(MessageConstants.TEMPLATE, args)`.

---

## 2. Phân loại 7 Nhóm Hardcode & Nơi Lưu trữ Chuẩn

```mermaid
graph TD
    HARDCODE["Toàn bộ Giá trị Hardcode trong Dự án"] --> MSG["1. common.MessageConstants.java"]
    HARDCODE --> API["2. common.ApiConstants.java"]

    MSG --> M1["Nhóm 1: Thông báo Ngoại lệ & Lỗi (Exception Messages)"]
    MSG --> M2["Nhóm 2: Thông báo Thành công (Success Messages)"]
    MSG --> M3["Nhóm 3: Keys và Trạng thái của Map (STATUS, SUCCESS, REJECTED, COUNT)"]
    MSG --> M4["Nhóm 4: Tên Tham số Ngữ cảnh Hibernate Filter (APP_ID, USER_APP_ID)"]

    API --> A1["Nhóm 5: Đường dẫn REST Endpoint (/api/courses, /delete, /restore)"]
    API --> A2["Nhóm 6: Tên Quyền & Chuỗi Phân quyền (ROLE_ADMIN, hasRole('ADMIN'))"]
    API --> A3["Nhóm 7: Biểu thức Chính quy Regex & Giá trị Mặc định (Pagination, Sort)"]
```

### Bảng Đối chiếu 7 Nhóm Hardcode

| Nhóm | Loại giá trị | Ví dụ Hardcode (CẤM) | Chuẩn hóa vào Common (BẮT BUỘC) |
| :---: | :--- | :--- | :--- |
| **1** | **Thông báo Ngoại lệ** | `"Không tìm thấy khóa học với ID: " + id` | `String.format(MessageConstants.COURSE_NOT_FOUND, id)` |
| **2** | **Thông báo Thành công** | `"Course deleted successfully"` | `MessageConstants.COURSE_DELETED_SUCCESS` |
| **3** | **Map Keys & Status** | `Map.of("status", "SUCCESS")`, `map.get("id")` | `Map.of(MessageConstants.STATUS, MessageConstants.SUCCESS)` |
| **4** | **Filter Param Names** | `filter.setParameter("appId", appId)` | `filter.setParameter(MessageConstants.APP_ID, appId)` |
| **5** | **REST URLs** | `@RequestMapping("/api/courses")` | `@RequestMapping(ApiConstants.BASE_COURSE_URL)` |
| **6** | **Security Roles** | `@PreAuthorize("hasRole('ADMIN')")` | `@PreAuthorize(ApiConstants.AUTH_HAS_ROLE_ADMIN)` |
| **7** | **Regex & Paging Defaults** | `"^[a-zA-Z0-9_]+$"`, `defaultValue = "10"` | `ApiConstants.REGEX_SAFE_IDENTIFIER`, `ApiConstants.DEFAULT_PAGE_SIZE` |

---

## 3. Quy trình 4 Bước Quét & Triệt Tiêu Hardcode cho AI Agent

Khi bắt đầu refactor một dự án, AI Agent phải thực thi tuần tự quy trình sau:

```mermaid
flowchart TD
    S1["Bước 1: Quét Tự động Toàn Dự án<br/>Chạy lệnh grep / Select-String phát hiện chuỗi hardcode"] --> S2
    S2["Bước 2: Phân loại & Khai báo Hằng số<br/>Đưa các chuỗi vào MessageConstants hoặc ApiConstants"] --> S3
    S3["Bước 3: Thay thế Mã nguồn (Refactor)<br/>Ánh xạ chuỗi cứng sang Constants + String.format"] --> S4
    S4["Bước 4: Kiểm tra lại (Verify)<br/>Biên dịch test-compile và quét lại đảm bảo 0 chuỗi sót"]
```

### Bước 1: Các lệnh Quét Tự động Phát hiện Hardcode

Agent có thể chạy các lệnh PowerShell/Bash sau để phát hiện các file vi phạm:

```powershell
# 1. Tìm tất cả các câu lệnh ném ngoại lệ chứa chuỗi hardcode:
Get-ChildItem -Path "src/main/java" -Recurse -Filter "*.java" | Select-String -Pattern 'throw new .*\("[^"]+"\)'

# 2. Tìm tất cả các Map.of hoặc map.get dùng chuỗi cứng:
Get-ChildItem -Path "src/main/java" -Recurse -Filter "*.java" | Select-String -Pattern 'Map\.of\("[^"]+"'

# 3. Tìm các đường dẫn URL hardcode trong Controller:
Get-ChildItem -Path "src/main/java" -Recurse -Filter "*.java" | Select-String -Pattern '@(RequestMapping|GetMapping|PostMapping|PutMapping|DeleteMapping)\("(/[^"]+)"\)'

# 4. Tìm các chuỗi Response text thuần:
Get-ChildItem -Path "src/main/java" -Recurse -Filter "*.java" | Select-String -Pattern 'ResponseEntity\.ok\("[^"]+"\)'
```

---

## 4. Các Mẫu Chuyển đổi Cụ thể (Concrete Refactoring Patterns)

### Pattern 1: Chuyển đổi Ném Ngoại lệ có Tham số (Parameterized Exceptions)

````carousel
```java
// ❌ TRƯỚC (BEFORE) - Nối chuỗi thủ công, rải rác
if (course == null) {
    throw new ResourceNotFoundException("Khong tim thay khoa hoc voi ID: " + id);
}
if (request.getEmail() != null) {
    throw new BadRequestException("Email " + email + " da ton tai!");
}
```
<!-- slide -->
```java
// ✅ SAU (AFTER) - Khai báo trong MessageConstants và dùng String.format
// Trong MessageConstants.java:
// public static final String COURSE_NOT_FOUND = "Không tìm thấy khóa học với ID: %d";
// public static final String EMAIL_ALREADY_EXISTS = "Email '%s' đã được sử dụng bởi sinh viên khác.";

if (course == null) {
    throw new ResourceNotFoundException(String.format(MessageConstants.COURSE_NOT_FOUND, id));
}
if (request.getEmail() != null) {
    throw new BadRequestException(String.format(MessageConstants.EMAIL_ALREADY_EXISTS, email));
}
```
````

### Pattern 2: Chuyển đổi Map Request & Response

````carousel
```java
// ❌ TRƯỚC (BEFORE) - Dùng chuỗi thô làm keys
public Map<String, String> delete(Map<String, String> body) {
    String id = body.get("id");
    if (id == null) {
        throw new RuntimeException("ID is empty");
    }
    return Map.of("status", "SUCCESS", "message", "Deleted");
}
```
<!-- slide -->
```java
// ✅ SAU (AFTER) - 100% keys và message lấy từ MessageConstants
public Map<String, String> delete(Map<String, String> body) {
    if (body == null || !body.containsKey("id") || body.get("id") == null || body.get("id").isBlank()) {
        throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
    }
    String id = body.get("id").trim();
    // ... xử lý qua DAO ...
    return Map.of(
            MessageConstants.STATUS, MessageConstants.SUCCESS,
            MessageConstants.MESSAGE, MessageConstants.COURSE_DELETED_SUCCESS
    );
}
```
````

### Pattern 3: Chuyển đổi Đường dẫn REST Controller & Phân quyền

````carousel
```java
// ❌ TRƯỚC (BEFORE) - Hardcode URL và Role trong Controller
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) { ... }
}
```
<!-- slide -->
```java
// ✅ SAU (AFTER) - Khai báo trong ApiConstants
@RestController
@RequestMapping(ApiConstants.BASE_COURSE_URL)
public class CourseRestImpl implements CourseRest {

    @DeleteMapping("/{id}")
    @PreAuthorize(ApiConstants.AUTH_HAS_ROLE_ADMIN)
    public ResponseEntity<Map<String, String>> deleteCourse(@PathVariable Long id) { ... }
}
```
````

---

## 5. Checklist Nghiệm thu Zero-Hardcode (Zero-Hardcode Acceptance Checklist)

Trước khi coi một dự án là đã chuẩn hóa hoàn tất, Agent phải kiểm tra:

- [ ] **Không còn chuỗi text lỗi tiếng Việt hoặc tiếng Anh nào nằm trực tiếp trong file Service.**
- [ ] **Tất cả các lệnh `throw new ...` đều truyền message qua `MessageConstants.*` hoặc `String.format(MessageConstants.*, ...)`.**
- [ ] **Tất cả các `@RequestMapping` trên Controller đều dùng hằng số từ `ApiConstants.BASE_*_URL`.**
- [ ] **Các chuỗi trạng thái (`"SUCCESS"`, `"REJECTED"`, `"ACTIVE"`, `"INACTIVE"`) đều thay bằng `MessageConstants.*`.**
- [ ] **Các keys của Map (`"status"`, `"message"`, `"count"`, `"totalInserted"`, `"id"`) đều lấy từ `MessageConstants.*`.**
- [ ] **Toàn bộ dự án biên dịch thành công 100% bằng `./mvnw clean test-compile`.**
