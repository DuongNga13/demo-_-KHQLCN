# Chuẩn mực Lập trình Phòng vệ & Xử lý Nghiệp vụ Tầng Service (Defensive Programming)

Tài liệu RAG này hướng dẫn cách áp dụng mô hình **Lập trình phòng vệ (Defensive Service Pattern)** và xử lý ngoại lệ theo mẫu chuẩn của Giảng viên.

---

## 1. Mẫu Code Chuẩn từ Giảng viên (Reference Pattern 2)

```java
@Override
@Transactional
public Map<String, String> update(UserInfoWrapper userInfoWrapper) {
    logger.info("userInfoWrapper is :{}", userInfoWrapper);
    if (userInfoWrapper.getId() != null) {
        UserInfo userInfo = userInfoDao.findByPk(userInfoWrapper.getId());
        if (userInfo != null) {

            if (userInfoWrapper.getStatus().equals(REJECTED)) {
                userInfo.setStatus(REJECTED);
                userInfoDao.update(userInfo);
                return Map.of(STATUS, SUCCESS);
            } else {
                List<String> orgList = getOrganizationList(userInfoWrapper);
                if (CollectionUtils.isEmpty(orgList) || !orgList.contains(userInfo.getOrganisation())) {
                    createOrganizationUM(userInfoWrapper);
                }
                return createUserUM(userInfoWrapper, userInfo);
            }
        } else
            throw new ValidationException(NO_USER_WITH_SUCH_ID);
    } else {
        throw new ValidationException(ID_FIELD_CANNOT_BE_EMPTY);
    }
}
```

---

## 2. 7 Bước trong Luồng Nghiệp vụ Phòng vệ (The 7-Step Lifecycle Flow)

Mọi phương thức ghi / sửa đổi dữ liệu trong tầng Service (đặc biệt là các hàm `update`, `delete`, `restore`, hoặc xử lý trạng thái) **bắt buộc phải tuân thủ đúng quy trình 7 bước sau**:

```mermaid
flowchart TD
    S1["Bước 1: Ghi log đầu vào<br/>logger.info('... request is: {}', request)"] --> S2{"Bước 2: Kiểm tra ID<br/>id != null && !id.isBlank()?"}
    S2 -- "Không (null / rỗng)" --> E1["Ném ValidationException<br/>(ID_FIELD_CANNOT_BE_EMPTY)"]
    S2 -- "Hợp lệ" --> S3["Bước 3: Truy vấn qua DAO<br/>entity = entityDao.findByPk(id)"]
    S3 --> S4{"Bước 4: Kiểm tra tồn tại<br/>entity != null?"}
    S4 -- "Không tìm thấy" --> E2["Ném ValidationException<br/>(NO_RECORD_WITH_SUCH_ID)"]
    S4 -- "Đã tìm thấy" --> S5{"Bước 5: Phân nhánh trạng thái<br/>status == REJECTED / ACTIVE?"}
    S5 -- "Trạng thái đặc biệt" --> S5A["Cập nhật trạng thái + DAO.update(entity)"]
    S5 -- "Cập nhật dữ liệu" --> S5B["Validate dữ liệu con / map fields + DAO.update(entity)"]
    S5A --> S6["Bước 6: Giao dịch thành công"]
    S5B --> S6
    S6 --> S7["Bước 7: Trả về Map Response chuẩn<br/>return Map.of(STATUS, SUCCESS, MESSAGE, ...)"]
```

---

## 3. Khai báo Ngoại lệ `ValidationException` Chuẩn

Ngoại lệ này đại diện cho các lỗi vi phạm nghiệp vụ hoặc dữ liệu đầu vào không hợp lệ từ phía client.

```java
package com.company.project.common.exception;

public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

Đăng ký bắt ngoại lệ tại `GlobalExceptionHandler` để trả về HTTP 400 Bad Request rõ ràng:

```java
@ExceptionHandler(ValidationException.class)
public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, HttpServletRequest request) {
    logger.warn("Validation error on [{}]: {}", request.getRequestURI(), ex.getMessage());
    ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage(),
            request.getRequestURI()
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
}
```

---

## 4. Mẫu Áp dụng Hoàn chỉnh vào Thực tế

### Ví dụ: Hàm Cập nhật theo Map tại Service

```java
@Override
@Transactional
public Map<String, String> update(Map<String, Object> requestMap) {
    logger.info("requestMap for Course update is: {}", requestMap);

    // Bước 1 & 2: Kiểm tra ID bắt buộc
    if (requestMap == null || !requestMap.containsKey("id") || requestMap.get("id") == null || requestMap.get("id").toString().isBlank()) {
        throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
    }

    Long id;
    try {
        id = Long.valueOf(String.valueOf(requestMap.get("id")).trim());
    } catch (NumberFormatException e) {
        throw new ValidationException(String.format(MessageConstants.PARAM_TYPE_MISMATCH, "id", requestMap.get("id")));
    }

    // Bước 3: Tìm kiếm thực thể qua DAO findByPk
    Course course = courseDao.findByPk(id);

    // Bước 4: Kiểm tra bản ghi tồn tại
    if (course == null) {
        throw new ValidationException(String.format(MessageConstants.NO_RECORD_WITH_SUCH_ID, id));
    }

    // Bước 5: Phân nhánh & Cập nhật các trường
    if (requestMap.containsKey("title") && requestMap.get("title") != null) {
        course.setTitle(String.valueOf(requestMap.get("title")).trim());
    }
    if (requestMap.containsKey("duration") && requestMap.get("duration") != null) {
        course.setDuration(Integer.valueOf(String.valueOf(requestMap.get("duration")).trim()));
    }
    if (requestMap.containsKey("price") && requestMap.get("price") != null) {
        course.setPrice(Double.valueOf(String.valueOf(requestMap.get("price")).trim()));
    }

    // Bước 6: Lưu qua DAO
    courseDao.update(course);

    // Bước 7: Trả về Map Response chuẩn hóa
    return Map.of(
            MessageConstants.STATUS, MessageConstants.SUCCESS,
            MessageConstants.MESSAGE, MessageConstants.COURSE_UPDATED_SUCCESS
    );
}
```

---

## 5. Checklist Áp dụng cho Coding Agent

- [ ] Phương thức Service có ghi log tham số đầu vào bằng `logger.info(...)`.
- [ ] Bắt buộc kiểm tra ID trước khi xử lý, ném `ValidationException(ID_FIELD_CANNOT_BE_EMPTY)` nếu thiếu.
- [ ] Sử dụng `dao.findByPk(id)` thay vì truy vấn JPQL/HQL thủ công.
- [ ] Ném `ValidationException(NO_RECORD_WITH_SUCH_ID)` nếu bản ghi không tồn tại.
- [ ] Không hardcode chuỗi thông báo, luôn lấy từ `MessageConstants`.
- [ ] Trả về `Map.of(STATUS, SUCCESS, ...)` cho các tác vụ cập nhật/xóa theo yêu cầu.
