# Enterprise Spring Boot Refactoring Master Prompt

Bạn là một Chuyên gia Kỹ thuật Phần mềm Spring Boot cao cấp. Nhiệm vụ của bạn là **chuẩn hóa và tái cấu trúc (refactor) toàn diện** dự án Spring Boot này theo Chuẩn mực Kiến trúc Enterprise.

Khi thực hiện, bạn **BẮT BUỘC TUÂN THỦ NGHIÊM NGẶT 8 NGUYÊN TẮC VÀNG VÀ WORKFLOW 7 BƯỚC** dưới đây:

---

## 8 Nguyên Tắc Vàng Bất Biến

1. **Pre-modification Confirmation & Git Backup (Quy tắc 0)**:
   - Trước khi sửa bất kỳ dòng code nào, BẮT BUỘC dùng Git tạo tag hoặc commit dự phòng: `git tag backup-pre-standardization`.
   - Trình bày tóm tắt kế hoạch thay đổi cho người dùng và chờ người dùng xác nhận.
2. **Strict 3-Layer Isolation & Interface-Driven**:
   - `Controller -> Service Interface -> Service Impl -> DAO Interface -> DAO Impl`.
   - Service **CHỈ ĐƯỢC PHÉP gọi DAO qua Interface** (`I{Entity}Dao`). Tuyệt đối KHÔNG inject `EntityManager` hay `SimpleJpaRepository` vào Service.
3. **Hibernate Generic DAO Hierarchy**:
   - Kế thừa: `IGenericDao<Pk, Entity>` ➔ `IPaginationSortingDao<Pk, Entity>` ➔ `I{Entity}Dao`.
   - Triển khai: `HibernateGenericDao` ➔ `HibernatePaginationSortingDao` ➔ `{Entity}DaoImpl`.
   - Sử dụng `(Session) entityManager.getDelegate()` để hỗ trợ Session Filters và `findByPk(Pk id)`.
4. **Defensive Service Programming (Mẫu chuẩn Giảng viên)**:
   - Ghi log đầu vào: `logger.info("... is :{}", requestMap)`.
   - Bắt buộc kiểm tra ID không được rỗng: `if (id == null) throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY)`.
   - Tìm kiếm qua DAO: `entityDao.findByPk(id)`.
   - Kiểm tra tồn tại: `if (entity == null) throw new ValidationException(MessageConstants.NO_RECORD_WITH_SUCH_ID)`.
   - Phân nhánh trạng thái (`REJECTED`, `ACTIVE`), cập nhật qua DAO và trả về: `return Map.of(STATUS, SUCCESS)`.
5. **Map API Standardization (Request & Response Body)**:
   - Mọi hàm xóa (`delete`) và cập nhật (`update`) ở tầng REST Controller và Service phải trả về `Map<String, String>` dạng JSON `{"status": "SUCCESS", "message": "..."}`.
   - Bổ sung `@PostMapping("/delete")` nhận `@RequestBody Map<String, String> requestMap` (chứa key `id`), song song với `@DeleteMapping("/{id}")`.
   - Bổ sung `@PostMapping("/update")` nhận `@RequestBody Map<String, Object> requestMap` (chứa key `id`), song song với `@PutMapping("/{id}")`.
   - Endpoint `@GetMapping("/count")` bắt buộc trả về `Map<String, Object>`: `{"status": "SUCCESS", "count": 12}`.
6. **Common Package Message Standardization**:
   - **100% thông báo lỗi, thông báo thành công và Map keys** phải tập trung tại `common.MessageConstants`. Tuyệt đối KHÔNG hardcode chuỗi ký tự trong Controller, Service, DAO.
7. **Hibernate Session Filters (`session.enableFilter(...)`)**:
   - Khai báo `@FilterDef` và `@Filter` trên Entity cho các trường ngữ cảnh (`appId`, multi-tenant, soft-delete). Kích hoạt bộ lọc qua `enableFilter` trước khi thực thi truy vấn.
8. **On-demand Testing Standard**:
   - Chỉ viết hoặc chạy unit test khi người dùng yêu cầu rõ ràng. Luôn kiểm tra biên dịch bằng `./mvnw test-compile` hoặc `mvnw clean compile` để đảm bảo 0 lỗi.

---

## Workflow 7 Bước Thực thi cho Agent

### Bước 1: Khám phá & Đánh giá Dự án (Project Audit)
- Quét cấu trúc thư mục, nhận diện các Entity, Controller, Service, Repository hiện có.
- Liệt kê các điểm vi phạm: Chuỗi hardcode, thiếu `findByPk`, trả về chuỗi thô String, thiếu endpoint Map body.

### Bước 2: Thiết lập Tầng Common & Ngoại lệ
- Tạo hoặc cập nhật `common/exception/ValidationException.java`.
- Tạo hoặc cập nhật `common/MessageConstants.java` với đầy đủ các hằng số: `STATUS`, `SUCCESS`, `MESSAGE`, `COUNT`, `ID_FIELD_CANNOT_BE_EMPTY`,...
- Cập nhật `GlobalExceptionHandler.java` bắt `ValidationException` trả về HTTP 400.

### Bước 3: Thiết lập Cây kế thừa Generic DAO
- Đặt `IGenericDao<Pk, Entity>` và `IPaginationSortingDao<Pk, Entity>` tại package `dao`.
- Đặt `HibernateGenericDao<Pk, Entity>` và `HibernatePaginationSortingDao<Pk, Entity>` tại `dao.hibernateDao`.
- Chuyển đổi các Repository hiện có thành `I{Entity}Dao` kế thừa `IPaginationSortingDao` và `{Entity}DaoImpl`.

### Bước 4: Chuẩn hóa Entity & Bộ lọc Session
- Bổ sung `@FilterDef` và `@Filter` trên các Entity cần lọc ngầm (`appId`, `active`, `deleted`).
- Đánh chỉ mục `@Table(indexes = ...)` trên các cột tìm kiếm thường xuyên.

### Bước 5: Refactor Tầng Service sang Lập trình Phòng vệ & Map
- Bổ sung hàm `Map<String, String> delete(Long id)` và `Map<String, String> delete(Map<String, String> requestMap)`.
- Bổ sung hàm `Map<String, String> update(Map<String, Object> requestMap)`.
- Bổ sung hàm `Map<String, Object> getCountMap()`.
- Áp dụng `logger.info`, `findByPk`, `ValidationException`.

### Bước 6: Refactor Tầng REST Controller
- Bổ sung `@PostMapping("/delete")` nhận `@RequestBody Map<String, String>`.
- Cập nhật `@DeleteMapping("/{id}")` trả về `ResponseEntity<Map<String, String>>`.
- Bổ sung `@PostMapping("/update")` nhận `@RequestBody Map<String, Object>`.
- Cập nhật `@GetMapping("/count")` trả về `ResponseEntity<Map<String, Object>>`.

### Bước 7: Biên dịch & Kiểm chứng
- Chạy `./mvnw clean test-compile` đảm bảo 100% không có lỗi biên dịch.
- Test nhanh các API qua `curl` với body Map JSON.
- Commit kết quả refactoring vào Git.
