# Chuẩn mực Chuẩn hóa Thông báo & Xử lý Ngoại lệ (Common & Exceptions)

Tài liệu RAG này hướng dẫn cách tổ chức package `common`, loại bỏ hoàn toàn các chuỗi hardcode và tập trung toàn bộ thông báo hệ thống vào `MessageConstants.java`.

---

## 1. Nguyên tắc Bất biến về Thông báo (Rule 8: Common Standardization)

> **CẤM TUYỆT ĐỐI**: Không bao giờ viết chuỗi văn bản thông báo trực tiếp (hardcoded string literals) trong Controller, Service, DAO hay Exception throw.
> 
> **BẮT BUỘC**: 100% thông báo lỗi (Error messages), thông báo nghiệp vụ (Business messages), thông báo thành công (Success messages), chuỗi xác thực và các key trả về của Map **phải được khai báo dưới dạng `public static final String` tại `com.company.project.common.MessageConstants`**.

---

## 2. Cấu trúc Chuẩn của `MessageConstants.java`

```java
package com.company.project.common;

public final class MessageConstants {

    private MessageConstants() {
        // Chống khởi tạo instance
    }

    // =========================================================================
    // 1. Map Keys & System Status Strings
    // =========================================================================
    public static final String STATUS = "status";
    public static final String SUCCESS = "SUCCESS";
    public static final String MESSAGE = "message";
    public static final String COUNT = "count";
    public static final String TOTAL_INSERTED = "totalInserted";
    public static final String REJECTED = "REJECTED";
    public static final String ACTIVE = "ACTIVE";
    public static final String INACTIVE = "INACTIVE";
    public static final String APP_ID = "appId";
    public static final String USER_APP_ID = "userAppId";

    // =========================================================================
    // 2. Generic Validation Messages
    // =========================================================================
    public static final String ENTITY_CANNOT_BE_NULL = "Cannot process a null entity.";
    public static final String ID_FIELD_CANNOT_BE_EMPTY = "ID field cannot be empty.";
    public static final String NO_RECORD_WITH_SUCH_ID = "No record found with ID: %s";
    public static final String PARAM_TYPE_MISMATCH = "Tham số '%s' có giá trị '%s' không đúng kiểu dữ liệu yêu cầu";
    public static final String MALFORMED_JSON_REQUEST = "Dữ liệu gửi lên không đúng định dạng JSON.";

    // =========================================================================
    // 3. Business Success Messages
    // =========================================================================
    public static final String COURSE_DELETED_SUCCESS = "Course deleted successfully";
    public static final String COURSE_UPDATED_SUCCESS = "Course updated successfully";
    public static final String STUDENT_DELETED_SUCCESS = "Student deleted successfully";
    public static final String STUDENT_UPDATED_SUCCESS = "Student updated successfully";
    public static final String DOCUMENT_DELETED_SUCCESS = "Deleted successfully";
    public static final String DOCUMENT_RESTORED_SUCCESS = "Khôi phục tài liệu thành công: %s";
    public static final String BATCH_CREATED_SUCCESS = "Batch created successfully";
    public static final String OPERATION_SUCCESS = "Thao tác thành công";

    // =========================================================================
    // 4. Business Exception & Not Found Messages
    // =========================================================================
    public static final String COURSE_NOT_FOUND = "Không tìm thấy khóa học với ID: %d";
    public static final String STUDENT_NOT_FOUND = "Không tìm thấy sinh viên với ID: %d";
    public static final String DOCUMENT_NOT_FOUND = "Không tìm thấy tài liệu với ID: %s";
    public static final String EMAIL_ALREADY_EXISTS = "Email '%s' đã được sử dụng bởi sinh viên khác.";

    // =========================================================================
    // 5. Security & HTTP Errors
    // =========================================================================
    public static final String ACCESS_DENIED = "Truy cập bị từ chối. Bạn không có quyền thực hiện thao tác này.";
    public static final String AUTHENTICATION_REQUIRED = "Yêu cầu xác thực tài khoản để truy cập.";
    public static final String INTERNAL_SERVER_ERROR = "Đã xảy ra lỗi hệ thống, vui lòng thử lại sau.";
    public static final String BAD_REQUEST = "Yêu cầu không hợp lệ.";
}
```

---

## 3. Hệ thống Ngoại lệ Nghiệp vụ (Custom Exception Hierarchy)

```text
RuntimeException
├── ValidationException           (HTTP 400 Bad Request - Lỗi nghiệp vụ phòng vệ)
├── BadRequestException           (HTTP 400 Bad Request - Lỗi logic tham số)
├── ResourceNotFoundException     (HTTP 404 Not Found - Bản ghi không tồn tại)
└── StorageException              (HTTP 500 Internal Error - Lỗi lưu trữ file/MinIO)
```

### Triển khai `GlobalExceptionHandler.java`

```java
package com.company.project.common.exception;

import com.company.project.common.MessageConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(ValidationException ex, HttpServletRequest request) {
        logger.warn("Validation Exception on {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFoundException(ResourceNotFoundException ex, HttpServletRequest request) {
        logger.warn("Resource Not Found on {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequestException(BadRequestException ex, HttpServletRequest request) {
        logger.warn("Bad Request on {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex, HttpServletRequest request) {
        logger.error("Unhandled Exception on {}: ", request.getRequestURI(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, MessageConstants.INTERNAL_SERVER_ERROR, request.getRequestURI());
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message, String path) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", path);
        return ResponseEntity.status(status).body(body);
    }
}
```

---

## 4. Checklist Áp dụng cho Coding Agent

- [ ] Toàn bộ thông báo được nhập khẩu từ `MessageConstants.*`.
- [ ] Mọi trường hợp tìm kiếm không thấy hoặc ID rỗng đều ném `ValidationException` hoặc `ResourceNotFoundException`.
- [ ] Không xuất hiện bất kỳ chuỗi cứng nào như `"Success"`, `"ID cannot be null"` trong Controller hay Service.


---

## 4. Cấu trúc Đối tượng Lỗi chuẩn RFC 7807 (`ErrorResponse`)

Khi hệ thống cần trả về chi tiết đối tượng lỗi hoàn chỉnh cho Frontend hiển thị biểu mẫu (form validation):

```java
package com.company.project.common.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> validationErrors;
}
```
