# Chuẩn mực Chuẩn hóa REST API với Map (Map API Standardization)

Tài liệu RAG này hướng dẫn cách chuẩn hóa các endpoint REST Controller và Service trong Spring Boot sang cấu trúc `Map<String, String>` và `Map<String, Object>`.

---

## 1. Lý do & Khi nào NÊN / KHÔNG NÊN dùng Map trong API?

| Loại API | Chuẩn hóa sang `Map` | Chi tiết triển khai | Lý do |
| :--- | :---: | :--- | :--- |
| **Xóa dữ liệu (Delete)** | **CÓ (BẮT BUỘC)** | Nhận JSON Map Body `{"id": "..."}` và trả về `{"status": "SUCCESS", "message": "..."}` | Chuẩn bảo mật (ẩn ID khỏi query log của Proxy/WAF), đúng chuẩn Postman request #4 của giảng viên. |
| **Cập nhật dữ liệu (Update Action)** | **CÓ (KHUYÊN DÙNG)** | Nhận JSON Map Body `{"id": 1, ...}` và trả về `{"status": "SUCCESS", "message": "..."}` | Cho phép cập nhật linh hoạt các trường tùy chọn mà không cần gửi toàn bộ đối tượng DTO. |
| **Khôi phục dữ liệu (Restore)** | **CÓ (BẮT BUỘC)** | Nhận `{"id": "..."}` và trả về `{"status": "SUCCESS", "message": "..."}` | Thao tác trạng thái nghiệp vụ. |
| **Thống kê / Đếm (Count)** | **CÓ (BẮT BUỘC)** | Trả về `{"status": "SUCCESS", "count": 12}` | Tránh lỗi parse khi Client mong đợi JSON mà Server trả về số nguyên thô (raw integer). |
| **Thao tác hàng loạt (Batch)** | **CÓ** | Trả về `{"status": "SUCCESS", "totalInserted": 5, "message": "..."}` | Tóm tắt kết quả xử lý giao dịch. |
| **Xem danh sách / Chi tiết / Phân trang** | **KHÔNG NÊN** | Giữ nguyên `List<DTO>`, `Page<DTO>`, `DTO` | Giữ nguyên tính an toàn kiểu dữ liệu (Type-Safety) của Java và không làm hỏng bảng dữ liệu Frontend. |
| **Download file nhị phân** | **KHÔNG** | Trả về `ResponseEntity<byte[]>` | Bắt buộc phải là mảng byte cho file PDF, Word, Excel. |

---

## 2. Chiến lược Tương thích Ngược Song song (Dual-Endpoint Strategy)

Để đảm bảo hệ thống nâng cấp không làm gãy (breaking changes) bất kỳ Web Frontend, Mobile App hoặc Postman tests nào đã có, **Agent luôn triển khai song song 2 cơ chế**:

```mermaid
graph LR
    subgraph Client_Requests["Yêu cầu từ Client"]
        R1["1. Modern Postman / Enterprise Client<br/>POST /api/courses/delete<br/>Body: {'id': '1'}"]
        R2["2. Legacy Client / Web UI<br/>DELETE /api/courses/1"]
    end

    subgraph Controller_Endpoints["REST Controller"]
        E1["@PostMapping('/delete')<br/>deleteCourseByMap(@RequestBody Map)"]
        E2["@DeleteMapping('/{id}')<br/>deleteCourse(@PathVariable Long id)"]
    end

    subgraph Service_Layer["Service Layer"]
        S1["courseService.delete(requestMap)"]
        S2["courseService.delete(id)"]
    end

    R1 --> E1 --> S1 --> S2
    R2 --> E2 --> S2
    S2 --> RESP["Map.of(STATUS, SUCCESS, MESSAGE, ...)"]
```

---

## 3. Mã nguồn Chi tiết Tầng REST Controller

### A. Interface `CourseRest.java`
```java
package com.company.project.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

public interface CourseRest {

    // 1. Xóa qua URL Path Variable (Legacy & Web UI)
    @DeleteMapping("/{id}")
    ResponseEntity<Map<String, String>> deleteCourse(@PathVariable Long id);

    // 2. Xóa qua JSON Map Body (Enterprise & Postman Test Template)
    @PostMapping("/delete")
    ResponseEntity<Map<String, String>> deleteCourseByMap(@RequestBody Map<String, String> requestMap);

    // 3. Cập nhật qua JSON Map Body
    @PostMapping("/update")
    ResponseEntity<Map<String, String>> updateCourseByMap(@RequestBody Map<String, Object> requestMap);

    // 4. Đếm số lượng trả về JSON Map
    @GetMapping("/count")
    ResponseEntity<Map<String, Object>> getCourseCount();
}
```

### B. Class triển khai `CourseRestImpl.java`
```java
package com.company.project.rest.impl;

import com.company.project.common.ApiConstants;
import com.company.project.rest.CourseRest;
import com.company.project.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(ApiConstants.BASE_COURSE_URL)
@CrossOrigin(origins = "*", maxAge = 3600)
public class CourseRestImpl implements CourseRest {

    private static final Logger logger = LoggerFactory.getLogger(CourseRestImpl.class);

    @Autowired
    private CourseService courseService;

    @Override
    public ResponseEntity<Map<String, String>> deleteCourse(Long id) {
        logger.info("REST: Deleting course by ID: {}", id);
        Map<String, String> result = courseService.delete(id);
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<Map<String, String>> deleteCourseByMap(Map<String, String> requestMap) {
        logger.info("REST: Deleting course by Map: {}", requestMap);
        Map<String, String> result = courseService.delete(requestMap);
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<Map<String, String>> updateCourseByMap(Map<String, Object> requestMap) {
        logger.info("REST: Updating course by Map: {}", requestMap);
        Map<String, String> result = courseService.update(requestMap);
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<Map<String, Object>> getCourseCount() {
        logger.info("REST: Getting course count map");
        Map<String, Object> countMap = courseService.getCountMap();
        return ResponseEntity.ok(countMap);
    }
}
```

---

## 4. Mã nguồn Chi tiết Tầng Service

```java
@Override
public Map<String, String> delete(Long id) {
    logger.info("Service: Deleting course with ID: {}", id);
    if (id == null) {
        throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
    }
    Course existing = courseDao.findByPk(id);
    if (existing == null) {
        throw new ResourceNotFoundException(String.format(MessageConstants.COURSE_NOT_FOUND, id));
    }
    courseDao.delete(id);
    return Map.of(
            MessageConstants.STATUS, MessageConstants.SUCCESS,
            MessageConstants.MESSAGE, MessageConstants.COURSE_DELETED_SUCCESS
    );
}

@Override
public Map<String, String> delete(Map<String, String> requestMap) {
    logger.info("Service: Deleting course with request Map: {}", requestMap);
    if (requestMap == null || !requestMap.containsKey("id") || requestMap.get("id") == null || requestMap.get("id").isBlank()) {
        throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
    }
    try {
        Long id = Long.parseLong(requestMap.get("id").trim());
        return delete(id);
    } catch (NumberFormatException e) {
        throw new ValidationException(String.format(MessageConstants.PARAM_TYPE_MISMATCH, "id", requestMap.get("id")));
    }
}

@Override
public Map<String, Object> getCountMap() {
    Integer count = courseDao.getCount();
    return Map.of(
            MessageConstants.STATUS, MessageConstants.SUCCESS,
            MessageConstants.COUNT, count != null ? count : 0
    );
}
```

---

## 5. Checklist Áp dụng cho Coding Agent

- [ ] Các endpoint xóa có cả `@DeleteMapping("/{id}")` và `@PostMapping("/delete")`.
- [ ] Tham số map body được kiểm tra tồn tại key `"id"` và không rỗng.
- [ ] Phản hồi trả về luôn là `Map.of(MessageConstants.STATUS, MessageConstants.SUCCESS, ...)` chuyển thành JSON `{"status": "SUCCESS", "message": "..."}`.
- [ ] API `/count` trả về JSON `{"status": "SUCCESS", "count": ...}` thay vì raw integer.
