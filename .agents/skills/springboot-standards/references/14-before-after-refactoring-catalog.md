# Danh mục Chuyển đổi Trước & Sau Chuẩn hóa (Before vs After Refactoring Catalog)

Tài liệu RAG này cung cấp bảng so sánh mã nguồn đối chiếu trực tiếp **TRƯỚC (BEFORE)** và **SAU (AFTER)** khi chuẩn hóa một dự án Spring Boot sang chuẩn Enterprise. Mọi AI Coding Agent có thể dùng tài liệu này làm khuôn mẫu ánh xạ chính xác khi thực hiện refactoring.

---

## 1. Tầng REST Controller (API Layer)

### A. Endpoint Xóa (Delete Endpoint)

````carousel
```java
// ❌ TRƯỚC (BEFORE)
// - Chỉ hỗ trợ DELETE /{id}
// - Trả về chuỗi text thô (plain text string)
// - Không hỗ trợ JSON Map body

@DeleteMapping("/{id}")
public ResponseEntity<String> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.ok("Deleted successfully");
}
```
<!-- slide -->
```java
// ✅ SAU (AFTER) - Chuẩn Enterprise & Postman Collection
// - Giữ DELETE /{id} và bổ sung POST /delete nhận Map JSON Body
// - Phản hồi chuẩn hóa dạng Map<String, String> -> JSON {"status": "SUCCESS", "message": "..."}
// - Tương thích 100% với Frontend và Postman Template của giảng viên

@DeleteMapping("/{id}")
public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
    logger.info("REST: Deleting by ID: {}", id);
    Map<String, String> result = service.delete(id);
    return ResponseEntity.ok(result);
}

@PostMapping("/delete")
public ResponseEntity<Map<String, String>> deleteByMap(@RequestBody Map<String, String> requestMap) {
    logger.info("REST: Deleting by Map: {}", requestMap);
    Map<String, String> result = service.delete(requestMap);
    return ResponseEntity.ok(result);
}
```
````

### B. Endpoint Cập nhật (Update Endpoint)

````carousel
```java
// ❌ TRƯỚC (BEFORE)
// - Chỉ nhận DTO cứng qua PUT /{id}
// - Client buộc phải gửi đầy đủ mọi trường

@PutMapping("/{id}")
public ResponseEntity<Entity> update(@PathVariable Long id, @RequestBody RequestDTO dto) {
    return ResponseEntity.ok(service.update(id, dto));
}
```
<!-- slide -->
```java
// ✅ SAU (AFTER)
// - Giữ PUT /{id} nhận DTO (cho Web UI)
// - Bổ sung POST /update nhận Map<String, Object> (cho Enterprise Client / Teacher Pattern)
// - Trả về Map<String, String> {"status": "SUCCESS", "message": "..."}

@PutMapping("/{id}")
public ResponseEntity<Entity> update(@PathVariable Long id, @RequestBody RequestDTO dto) {
    return ResponseEntity.ok(service.update(id, dto));
}

@PostMapping("/update")
public ResponseEntity<Map<String, String>> updateByMap(@RequestBody Map<String, Object> requestMap) {
    logger.info("REST: Updating by Map: {}", requestMap);
    Map<String, String> result = service.update(requestMap);
    return ResponseEntity.ok(result);
}
```
````

### C. Endpoint Thống kê Đếm (Count Endpoint)

````carousel
```java
// ❌ TRƯỚC (BEFORE)
// Trả về số nguyên thô (dễ gây lỗi parse JSON trên client)
@GetMapping("/count")
public ResponseEntity<Integer> getCount() {
    return ResponseEntity.ok(service.getCount());
}
```
<!-- slide -->
```java
// ✅ SAU (AFTER)
// Trả về JSON Map chuẩn hóa {"status": "SUCCESS", "count": 12}
@GetMapping("/count")
public ResponseEntity<Map<String, Object>> getCount() {
    return ResponseEntity.ok(service.getCountMap());
}
```
````

---

## 2. Tầng Nghiệp vụ (Service Layer)

### A. Hàm Xóa (Delete Method)

````carousel
```java
// ❌ TRƯỚC (BEFORE)
// - Kiểu void
// - Không log
// - Không kiểm tra phòng vệ ID
// - Dùng getById không nhất quán
public void delete(Long id) {
    Entity entity = repository.findById(id).orElse(null);
    repository.delete(id);
}
```
<!-- slide -->
```java
// ✅ SAU (AFTER) - Lập trình phòng vệ & Trả về Map
@Override
public Map<String, String> delete(Long id) {
    logger.info("Service: Deleting entity with ID: {}", id);
    if (id == null) {
        throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
    }
    Entity existing = entityDao.findByPk(id);
    if (existing == null) {
        throw new ResourceNotFoundException(String.format(MessageConstants.RECORD_NOT_FOUND, id));
    }
    entityDao.delete(id);
    return Map.of(
            MessageConstants.STATUS, MessageConstants.SUCCESS,
            MessageConstants.MESSAGE, MessageConstants.DELETED_SUCCESS
    );
}

@Override
public Map<String, String> delete(Map<String, String> requestMap) {
    logger.info("Service: Deleting entity by Map: {}", requestMap);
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
```
````

### B. Hàm Cập nhật (Update Method theo Mẫu của Thầy)

````carousel
```java
// ❌ TRƯỚC (BEFORE)
public Entity update(Long id, DTO dto) {
    Entity e = repo.findById(id).get();
    e.setName(dto.getName());
    return repo.save(e);
}
```
<!-- slide -->
```java
// ✅ SAU (AFTER) - Mẫu chuẩn Giảng viên
@Override
@Transactional
public Map<String, String> update(Map<String, Object> requestMap) {
    logger.info("Service: requestMap for update is: {}", requestMap);

    // 1. Kiểm tra ID bắt buộc
    if (requestMap == null || !requestMap.containsKey("id") || requestMap.get("id") == null || requestMap.get("id").toString().isBlank()) {
        throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
    }

    Long id;
    try {
        id = Long.valueOf(String.valueOf(requestMap.get("id")).trim());
    } catch (NumberFormatException ex) {
        throw new ValidationException(String.format(MessageConstants.PARAM_TYPE_MISMATCH, "id", requestMap.get("id")));
    }

    // 2. Tìm kiếm qua DAO findByPk
    Entity entity = entityDao.findByPk(id);
    if (entity == null) {
        throw new ValidationException(String.format(MessageConstants.NO_RECORD_WITH_SUCH_ID, id));
    }

    // 3. Phân nhánh trạng thái & Cập nhật
    if (requestMap.containsKey("status") && MessageConstants.REJECTED.equals(requestMap.get("status"))) {
        entity.setStatus(MessageConstants.REJECTED);
        entityDao.update(entity);
        return Map.of(MessageConstants.STATUS, MessageConstants.SUCCESS);
    }

    if (requestMap.containsKey("name") && requestMap.get("name") != null) {
        entity.setName(String.valueOf(requestMap.get("name")).trim());
    }

    entityDao.update(entity);
    return Map.of(
            MessageConstants.STATUS, MessageConstants.SUCCESS,
            MessageConstants.MESSAGE, MessageConstants.UPDATED_SUCCESS
    );
}
```
````

---

## 3. Tầng Truy vấn Dữ liệu (DAO / Persistence Layer)

````carousel
```java
// ❌ TRƯỚC (BEFORE)
// - Service gọi trực tiếp SimpleJpaRepository hoặc EntityManager
// - Không có phân cấp DAO rõ ràng
// - Lặp lại code phân trang và sắp xếp ở mọi Repository

@Autowired
private CourseRepository courseRepository;
```
<!-- slide -->
```java
// ✅ SAU (AFTER)
// - Service CHỈ inject Interface ICourseDao
// - ICourseDao kế thừa IPaginationSortingDao<Long, Course>
// - Tận dụng 100% findByPk, getSession, enableFilter, search từ lớp cha

@Autowired
private ICourseDao courseDao;
```
````

---

## 4. Tầng Dùng chung & Thông báo (Common & Constants)

````carousel
```java
// ❌ TRƯỚC (BEFORE) - Hardcode rải rác khắp nơi
throw new RuntimeException("ID khong duoc de trong!");
throw new RuntimeException("Khong tim thay ban ghi voi ID: " + id);
return "Thanh cong";
```
<!-- slide -->
```java
// ✅ SAU (AFTER) - 100% tập trung tại MessageConstants
throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
throw new ResourceNotFoundException(String.format(MessageConstants.COURSE_NOT_FOUND, id));
return Map.of(
    MessageConstants.STATUS, MessageConstants.SUCCESS,
    MessageConstants.MESSAGE, MessageConstants.COURSE_DELETED_SUCCESS
);
```
````
