---
name: springboot-standards
description: >-
  Master engineering standards, universal project structure, architectural patterns, coding conventions, REST API design, JPA/Hibernate best practices, exception handling, and testing guidelines for any Spring Boot project. Use whenever creating, structuring, refactoring, reviewing, or testing features in any Spring Boot application, compatible with any coding agent.
---

# Universal Spring Boot Enterprise Standards & Refactoring Playbook

Cẩm nang quy chuẩn kỹ thuật toàn diện dùng để **thiết kế, phát triển và chuẩn hóa (refactor)** bất kỳ dự án Spring Boot nào (Spring Boot 3.x, 4.x / Java 17, 21+) theo **tiêu chuẩn Enterprise cao cấp**.

Tài liệu này được đóng gói kèm **Hệ thống RAG Chuyên sâu (Retrieval-Augmented Generation)** và **Mã nguồn Boilerplate sẵn sàng sao chép**, tương thích 100% với **mọi AI Coding Agent** (Antigravity, Claude Code, Cursor, Windsurf, GitHub Copilot, Roo Code, Aider) và các kỹ sư phần mềm.

---

## 1. Bản đồ Kiến trúc Tổng thể (Master Enterprise Architecture)

```mermaid
graph TD
    Client["Client / Web UI / Mobile / Postman"] --> REST_IF["1. REST Interfaces (CourseRest, StudentRest, DocumentRest)"]
    REST_IF --> REST_IMPL["REST Implementations (rest.impl.*)<br/>- Standard Map JSON Endpoints<br/>- POST /delete & POST /update with Map Body"]
    
    REST_IMPL --> SVC_IF["2. Service Interfaces (CourseService, StudentService, DocumentService)"]
    SVC_IMPL["Service Implementations (service.impl.*)<br/>- Defensive Programming: logger.info, id null check<br/>- findByPk & ValidationException<br/>- Status branching & Map.of(STATUS, SUCCESS)"] -.->|implements| SVC_IF
    
    SVC_IMPL --> DAO_IF["3. DAO Interfaces (ICourseDao, IStudentDao, IDocumentDao)"]
    DAO_IMPL["DAO Implementations (dao.impl.*)"] -.->|implements| DAO_IF
    
    DAO_IF --> IPS_DAO["IPaginationSortingDao<Pk, Entity>"]
    IPS_DAO --> IG_DAO["IGenericDao<Pk, Entity>"]
    
    DAO_IMPL --> HPS_DAO["HibernatePaginationSortingDao<Pk, Entity>"]
    HPS_DAO --> HG_DAO["HibernateGenericDao<Pk, Entity>"]
    HG_DAO --> SESSION["Hibernate Session & Filters<br/>- (Session) entityManager.getDelegate()<br/>- session.enableFilter(...)"]
    
    SVC_IMPL --> MINIO_SVC["MinioStorageService"]
    MINIO_SVC --> MINIO_STORE[("MinIO Object Storage<br/>(File Binaries)")]
    HG_DAO --> MYSQL_DB[("Relational Database<br/>(MySQL / PostgreSQL)")]
    
    subgraph Cross_Cutting["Cross-Cutting Concerns (Tầng Dùng chung)"]
        COMMON["common/MessageConstants.java<br/>(100% Messages & Status Strings)"]
        EX_HANDLER["common/exception/GlobalExceptionHandler.java<br/>(ValidationException -> HTTP 400)"]
    end
    
    REST_IMPL -.-> COMMON
    SVC_IMPL -.-> COMMON
    REST_IMPL -.-> EX_HANDLER
```

---

## 2. 11 Quy tắc Vàng Bất biến (The 11 Immutable Golden Rules)

Bất kỳ AI Agent hoặc kỹ sư nào khi phát triển hoặc chuẩn hóa dự án Spring Boot **bắt buộc phải tuân thủ nghiêm ngặt 11 quy tắc sau**:

| STT | Quy tắc cốt lõi | Chi tiết quy chuẩn | Tài liệu RAG tham khảo |
| :---: | :--- | :--- | :--- |
| **0** | **Pre-modification Confirmation & Git Backup** | **BẮT BUỘC:** Trước khi sửa code, luôn dùng Git tạo tag/commit dự phòng (`git tag backup-pre-standardization`). Trình bày chi tiết kế hoạch và hỏi lại người dùng trước khi thực thi. | [01-package-structure-and-layering.md](./references/01-package-structure-and-layering.md) |
| **1** | **Strict 3-Layer Isolation** | Mọi tầng (`rest`, `service`, `dao`) đều phân tách `interface` ở package gốc và class thực thi ở `.impl`. **Service CHỈ ĐƯỢC PHÉP gọi qua Interface DAO**. Tuyệt đối cấm tiêm `EntityManager` hay `SimpleJpaRepository` trực tiếp vào Service. | [01-package-structure-and-layering.md](./references/01-package-structure-and-layering.md) |
| **2** | **Hibernate Generic DAO Hierarchy** | Cây kế thừa chuẩn: `IGenericDao` ➔ `IPaginationSortingDao` ➔ `[IEntityDao]`. Triển khai: `HibernateGenericDao` ➔ `HibernatePaginationSortingDao` ➔ `[EntityDaoImpl]`. Tái sử dụng triệt để `findByPk`, `buildSort`, `search`. | [02-generic-hibernate-dao-hierarchy.md](./references/02-generic-hibernate-dao-hierarchy.md) |
| **3** | **Defensive Service Programming (Mẫu chuẩn Giảng viên)** | Ghi log đầu vào (`logger.info`), bắt buộc kiểm tra ID (`id == null ➔ ValidationException(ID_FIELD_CANNOT_BE_EMPTY)`), tra cứu qua `findByPk(id)`, kiểm tra tồn tại (`ValidationException(NO_RECORD_WITH_SUCH_ID)`), phân nhánh trạng thái và trả về `Map.of(STATUS, SUCCESS)`. | [05-defensive-service-and-validation.md](./references/05-defensive-service-and-validation.md) |
| **4** | **Map API Standardization** | Chuẩn hóa các API ghi/xóa/đếm: Bổ sung `@PostMapping("/delete")` và `@PostMapping("/update")` nhận `@RequestBody Map`, trả về `Map<String, String>` dạng JSON `{"status": "SUCCESS", "message": "..."}`. Endpoint `/count` trả về `Map<String, Object>`: `{"status": "SUCCESS", "count": 12}`. Giữ song song `@DeleteMapping("/{id}")` và `@PutMapping("/{id}")` để tương thích ngược 100% với UI. | [06-map-api-and-rest-standardization.md](./references/06-map-api-and-rest-standardization.md) |
| **5** | **Common Package Message Standardization (Rule 8)** | **100% thông báo lỗi, thông báo thành công và Map keys** phải tập trung tại `MessageConstants.java` và `ApiConstants.java` trong package `common`. Tuyệt đối cấm viết chuỗi hardcode phân tán trong Controller, Service, DAO. | [08-common-messages-and-exception-handling.md](./references/08-common-messages-and-exception-handling.md) |
| **6** | **Hibernate Session Filters (`session.enableFilter(...)`)** | Khai báo `@FilterDef` và `@Filter` trên Entity. Kích hoạt bộ lọc ngầm qua `enableFilter(filterName, param, value)` trong phiên làm việc Hibernate trước khi thực thi truy vấn HQL/Criteria. | [03-hibernate-session-filters-and-fiql.md](./references/03-hibernate-session-filters-and-fiql.md) |
| **7** | **On-demand Testing Standard** | **CHỈ VIẾT / CHẠY TEST KHI CÓ YÊU CẦU:** Không tự ý viết lại hoặc chạy test sau mỗi lần sửa code. Luôn kiểm tra khả năng biên dịch bằng `./mvnw clean test-compile` để đảm bảo 0 lỗi. | [13-testing-and-quality-standards.md](./references/13-testing-and-quality-standards.md) |
| **8** | **Ralph Loop Autonomous Execution Mode** | **VÒNG LẶP TỰ HÀNH CHỐNG CONTEXT ROT:** Lưu trạng thái trên đĩa (`prd.json`, `progress.txt`, Git log). Mỗi vòng lặp giải quyết ĐÚNG 1 atomic task, bắt buộc vượt qua cổng biên dịch (`mvnw test-compile`), tạo commit Git nguyên tử và xuất `RALPH_LOOP_COMPLETED` khi xong toàn bộ. | [15-ralph-loop-autonomous-refactoring.md](./references/15-ralph-loop-autonomous-refactoring.md) |
| **9** | **Utility Standards (Pure Technical Helpers)** | 100% lớp tiện ích là `public final class`, private constructor chặn khởi tạo (`throw UnsupportedOperationException`), pure static methods, không chứa logic nghiệp vụ (Zero business logic), null-safety phòng thủ tuyệt đối. | [11-utility-classes-and-technical-helpers.md](./references/11-utility-classes-and-technical-helpers.md) |
| **10** | **Security, RBAC & Data Encryption Standards** | Cấu hình Spring Security 6 component-based (`SecurityFilterChain`), kích hoạt `@EnableMethodSecurity`, bảo vệ endpoint qua `@PreAuthorize` với `RoleConstants`, mã hóa đối xứng AES-256 (CBC/GCM + PBKDF2) cho dữ liệu nhạy cảm qua `AttributeConverter`, và băm mật khẩu một chiều bằng `BCryptPasswordEncoder`. | [10-security-rbac-and-encryption-standards.md](./references/10-security-rbac-and-encryption-standards.md) |

---

## 3. Workflow 7 Bước Refactor Dự án Khác cho Coding Agent

Khi bạn chỉ định một Coding Agent (Antigravity, Cursor, Claude Code, Windsurf, etc.) chuẩn hóa một dự án Spring Boot mới hoặc cũ, Agent **phải thực hiện tuần tự theo quy trình 7 bước sau**:

```mermaid
flowchart TD
    B0["Bước 0: Git Safety Backup & Kế hoạch<br/>- git tag backup-pre-standardization<br/>- Trình bày kế hoạch & xin xác nhận"] --> B1
    B1["Bước 1: Audit & Khám phá Codebase<br/>- Quét cấu trúc package, Entity, DAO/Repo, Service, Controller<br/>- Lập danh sách các vi phạm (hardcoded strings, raw returns, missing Map endpoints)"] --> B2
    B2["Bước 2: Thiết lập Tầng Common & Ngoại lệ<br/>- Copy boilerplates: ValidationException.java, MessageConstants.java<br/>- Cập nhật GlobalExceptionHandler.java bắt ValidationException trả về HTTP 400"] --> B3
    B3["Bước 3: Thiết lập Cây Kế thừa Generic DAO<br/>- Copy: IGenericDao, IPaginationSortingDao, HibernateGenericDao, HibernatePaginationSortingDao<br/>- Chuyển đổi các Repository thành I{Entity}Dao và {Entity}DaoImpl"] --> B4
    B4["Bước 4: Chuẩn hóa Entity & Session Filters<br/>- Thêm @FilterDef, @Filter trên Entity (appId, deleted, active)<br/>- Kế thừa BaseAuditEntity, đánh chỉ mục @Table(indexes = ...)"] --> B5
    B5["Bước 5: Refactor Tầng Service sang Lập trình Phòng vệ & Map<br/>- Áp dụng logger.info, findByPk, ValidationException<br/>- Thêm delete(Map), update(Map), getCountMap() trả về Map.of(STATUS, SUCCESS)"] --> B6
    B6["Bước 6: Refactor Tầng REST Controller<br/>- Thêm POST /delete & POST /update nhận Map JSON body<br/>- Cập nhật DELETE /{id} & GET /count trả về Map<br/>- Giữ song song endpoint cũ để tương thích 100% với Web UI"] --> B7
    B7["Bước 7: Biên dịch, Kiểm thử & Bàn giao<br/>- Chạy ./mvnw clean test-compile (yêu cầu 0 lỗi)<br/>- Kiểm tra curl.exe trực tiếp<br/>- Git commit hoàn tất"]
```

---

## 4. Danh mục Tài liệu RAG Chuyên sâu (Deep-dive RAG Knowledge Base)

Tất cả các tài liệu kỹ thuật chi tiết đặt tại thư mục `references/` dùng cho việc truy xuất thông tin (RAG):

* **[01. Phân tầng kiến trúc & Quy tắc Cách ly](./references/01-package-structure-and-layering.md)**: Quy tắc 3 tầng nghiêm ngặt, Interface-Impl, Constructor Injection, DTO-Entity Isolation.
* **[02. Cây kế thừa Generic Hibernate DAO Hierarchy](./references/02-generic-hibernate-dao-hierarchy.md)**: Cấu trúc `IGenericDao` ➔ `IPaginationSortingDao`, unwrap `(Session) entityManager.getDelegate()`, `findByPk`, chống SQL injection qua `isValidIdentifier`.
* **[03. Bộ lọc Hibernate Session Filters & Dynamic Search](./references/03-hibernate-session-filters-and-fiql.md)**: Mẫu code 1 của Giảng viên, `@FilterDef`, `@Filter`, `session.enableFilter(...)`, FIQL dynamic search với `lowerLimit`, `upperLimit`.
* **[04. Chuẩn mực Tầng Dữ liệu, JPA & BaseAuditEntity](./references/04-persistence-data-jpa-and-audit.md)**: Lớp thực thể cơ sở `BaseAuditEntity`, chống lỗi N+1 Query (`@EntityGraph`, `JOIN FETCH`), quản lý giao dịch `@Transactional(readOnly = true)`.
* **[05. Lập trình Phòng vệ & Xử lý Nghiệp vụ Service](./references/05-defensive-service-and-validation.md)**: Mẫu code 2 của Giảng viên, `logger.info`, `findByPk`, `ValidationException`, phân nhánh trạng thái `REJECTED`/`ACTIVE`, trả về `Map.of(STATUS, SUCCESS)`.
* **[06. Chuẩn hóa REST API với Map (Map API Standardization)](./references/06-map-api-and-rest-standardization.md)**: Xóa/sửa qua Map JSON body, chuyển đổi response sang `Map<String, String>`, chiến lược tương thích ngược Dual-Endpoint.
* **[07. Chuẩn mực Thiết kế REST API & Response Wrapper](./references/07-rest-api-design-and-status-codes.md)**: Quy chuẩn đặt tên URI (Plural nouns, kebab-case), bảng mã trạng thái HTTP chuẩn (200, 201, 400, 401, 403, 404), Unified ApiResponse Wrapper.
* **[08. Chuẩn hóa Thông báo & Xử lý Ngoại lệ (Common & Exceptions)](./references/08-common-messages-and-exception-handling.md)**: Quy tắc 8 tập trung 100% thông báo vào `MessageConstants.java`, `GlobalExceptionHandler`, đối tượng lỗi RFC 7807 `ErrorResponse`.
* **[09. Quy chuẩn Triệt tiêu Hoàn toàn Hardcode vào Common (Zero-Hardcode Protocol)](./references/09-zero-hardcode-standardization-protocol.md)**: Hướng dẫn quét tự động và chuẩn hóa 7 nhóm chuỗi hardcode (lỗi, thành công, keys, URLs, roles, regex) vào `MessageConstants.java` và `ApiConstants.java`.
* **[10. Chuẩn mực Bảo mật, Phân quyền (RBAC) & Mã hóa Dữ liệu](./references/10-security-rbac-and-encryption-standards.md)**: Kiến trúc phân quyền RBAC đa tầng, ma trận quyền hạn, hằng số `RoleConstants`, bảo vệ qua `@PreAuthorize`, mã hóa dữ liệu nhạy cảm AES-256 kèm IV qua `AttributeConverter`, băm mật khẩu `BCrypt`, cấu hình đa môi trường.
* **[11. Chuẩn hóa Lớp Tiện ích Kỹ thuật (Utility Classes & Technical Helpers)](./references/11-utility-classes-and-technical-helpers.md)**: 5 nguyên tắc thiết kế utility, pure static methods, null-safety, hướng dẫn chi tiết và ứng dụng `AESUtil`, `DateTimeUtil`, `FileUtil`, `StringUtil`, `SecurityUtil`.
* **[12. Quản lý Tài liệu & MinIO Storage](./references/12-minio-document-and-soft-delete.md)**: Tách biệt nhị phân MinIO và metadata DB, tự động tăng phiên bản `v + 1.0`, xóa mềm và khôi phục (restore), mã hóa AES binary.
* **[13. Chuẩn mực Kiểm thử Tự động (Testing Standards)](./references/13-testing-and-quality-standards.md)**: Kim tự tháp kiểm thử, BDD Style `@DisplayName`, unit test Service với Mockito thuần túy, WebMvcTest cho Controller, quy tắc On-Demand Testing.
* **[14. Danh mục Chuyển đổi Trước & Sau (Before vs After Catalog)](./references/14-before-after-refactoring-catalog.md)**: Bảng đối chiếu code TRƯỚC và SAU chuẩn hóa cho Controller, Service, DAO, Entity, và Exception.
* **[15. Chuẩn mực Vòng lặp Tự hành Ralph Loop (Ralph Loop Autonomous Refactoring)](./references/15-ralph-loop-autonomous-refactoring.md)**: Kỹ thuật vận hành vòng lặp tự hành chống suy thoái ngữ cảnh (Context Rot), quản lý trạng thái qua `prd.json`, `progress.txt`, atomic Git commits và circuit-breaker.
* **[16. Cẩm Nang Đặc Tả API & Chuẩn Map API Dành Riêng Cho Frontend](./references/16-frontend-api-contract-and-map-spec.md)**: Quy chuẩn giao tiếp Backend-Frontend, bảng tra cứu Map API (delete, update, count), TypeScript interfaces, Axios/Fetch code snippets, và hướng dẫn Swagger UI tương tác trực tiếp.

---

## 5. Mã nguồn Boilerplate, Ralph Scripts & Master Prompts (Resources)

Thư mục `resources/` chứa các tệp mã nguồn và prompt sẵn sàng sử dụng:

### A. Mã nguồn Java Boilerplate (`resources/boilerplates/`)
- [`ValidationException.java`](./resources/boilerplates/ValidationException.java): Ngoại lệ nghiệp vụ phòng vệ chuẩn.
- [`MessageConstants.java`](./resources/boilerplates/MessageConstants.java): Khung hằng số thông báo, keys và status.
- [`ApiConstants.java`](./resources/boilerplates/ApiConstants.java): Khung hằng số định tuyến URL REST, query params, roles và regex.
- [`RoleConstants.java`](./resources/boilerplates/RoleConstants.java): Khung hằng số chuẩn hóa vai trò (Roles), phân quyền (Authorities) và biểu thức SpEL `@PreAuthorize`.
- [`SecurityConfig.java`](./resources/boilerplates/SecurityConfig.java): Cấu hình Spring Security 6 component-based với CORS, CSRF disable, Stateless Session, `@EnableMethodSecurity`.
- [`SecurityUtil.java`](./resources/boilerplates/SecurityUtil.java): Tiện ích trích xuất thông tin người dùng hiện tại, roles từ `SecurityContextHolder`.
- [`AESUtil.java`](./resources/boilerplates/AESUtil.java): Tiện ích mã hóa đối xứng AES-256 (CBC, GCM, PBKDF2, IV generation, String/File stream).
- [`AesEncryptConverter.java`](./resources/boilerplates/AesEncryptConverter.java): JPA AttributeConverter tự động mã hóa/giải mã cột nhạy cảm Entity bằng AES-256.
- [`DateTimeUtil.java`](./resources/boilerplates/DateTimeUtil.java): Tiện ích định dạng ngày giờ, parse chuỗi, chuyển đổi Epoch millis.
- [`FileUtil.java`](./resources/boilerplates/FileUtil.java): Tiện ích chống Path Traversal, validate ký tự đặc biệt, format dung lượng file.
- [`StringUtil.java`](./resources/boilerplates/StringUtil.java): Tiện ích che mờ dữ liệu nhạy cảm (masking), chuyển đổi URL slug tiếng Việt, validate rỗng.
- [`IGenericDao.java`](./resources/boilerplates/IGenericDao.java): Interface Generic DAO gốc.
- [`HibernateGenericDao.java`](./resources/boilerplates/HibernateGenericDao.java): Triển khai Hibernate Generic DAO với Session và Filter.
- [`IPaginationSortingDao.java`](./resources/boilerplates/IPaginationSortingDao.java): Interface DAO phân trang, sắp xếp và FIQL.
- [`HibernatePaginationSortingDao.java`](./resources/boilerplates/HibernatePaginationSortingDao.java): Triển khai phân trang, sắp xếp và search an toàn.
- [`MinioStorageService.java`](./resources/boilerplates/MinioStorageService.java): Dịch vụ lưu trữ đối tượng MinIO mã hóa nhị phân AES-256.
- [`OpenApiConfig.java`](./resources/boilerplates/OpenApiConfig.java): Cấu hình tài liệu hóa Swagger / OpenAPI 3.0 với HTTP Basic & Bearer.
- [`GlobalExceptionHandler.java`](./resources/boilerplates/GlobalExceptionHandler.java): Xử lý ngoại lệ toàn cục trả về JSON Map.
- [`BaseAuditEntity.java`](./resources/boilerplates/BaseAuditEntity.java): Entity cha tự động ghi nhận thời gian và cờ xóa mềm.

### B. Bộ công cụ Vòng lặp Tự hành Ralph Loop (`resources/ralph/`)
- [`ralph.ps1`](./resources/ralph/ralph.ps1): Kịch bản chạy vòng lặp tự hành cho Windows PowerShell.
- [`ralph.sh`](./resources/ralph/ralph.sh): Kịch bản chạy vòng lặp tự hành cho Linux / macOS / Git Bash.
- [`PROMPT.md`](./resources/ralph/PROMPT.md): Chỉ thị vòng lặp bất biến nạp cho Agent ở mỗi vòng lặp.
- [`prd.json`](./resources/ralph/prd.json): Mẫu đặc tả danh sách task nguyên tử với trạng thái PENDING/COMPLETED.
- [`progress.txt`](./resources/ralph/progress.txt): Nhật ký tiến độ ghi nhận công việc qua từng vòng lặp.

### C. Master Prompts cho Coding Agent (`resources/prompts/`)
- [`refactor-agent-prompt.md`](./resources/prompts/refactor-agent-prompt.md): Prompt lệnh toàn diện để yêu cầu Agent tiến hành chuẩn hóa một dự án mới.
- [`audit-agent-prompt.md`](./resources/prompts/audit-agent-prompt.md): Prompt yêu cầu Agent kiểm định và xuất Báo cáo Đánh giá Tuân thủ (Audit Report) trước khi sửa code.
- [`universal-agent-prompt.md`](./resources/universal-agent-prompt.md): Hướng dẫn nhúng bộ skill này vào Cursor (`.cursorrules`), Claude Code (`CLAUDE.md`), Windsurf (`.windsurfrules`), GitHub Copilot.

---

## 6. Hướng dẫn Sao chép & Kích hoạt cho Dự án Mới (Portability & Execution)

### Cách 1: Chạy Tương tác Bình thường (Interactive Agent Session)
1. Sao chép thư mục skill sang dự án mục tiêu:
   ```bash
   cp -r .agents/skills/springboot-standards /path/to/target-project/.agents/skills/
   ```
2. Ra lệnh cho Agent:
   > *"Hãy đọc kỹ file `.agents/skills/springboot-standards/SKILL.md` và file `resources/prompts/refactor-agent-prompt.md` để tiến hành chuẩn hóa toàn bộ dự án này theo chuẩn Enterprise."*

### Cách 2: Chạy Tự hành qua Đêm với Ralph Loop (Autonomous Overnight Mode)
1. Sao chép bộ công cụ Ralph Loop từ `resources/ralph/` ra thư mục gốc của dự án mục tiêu:
   ```powershell
   Copy-Item -Path ".\.agents\skills\springboot-standards\resources\ralph\*" -Destination ".\" -Recurse
   ```
2. Điều chỉnh danh sách các task trong file `prd.json` cho phù hợp với các module cần refactor.
3. Chạy kịch bản vòng lặp:
   ```powershell
   # Trên Windows PowerShell:
   .\ralph.ps1 -MaxIterations 20
   ```
   Agent sẽ tự động nhặt từng task, thực hiện mã hóa, chạy `./mvnw clean test-compile`, tự commit Git nguyên tử và chỉ dừng lại khi toàn bộ PRD hoàn tất 100%!
