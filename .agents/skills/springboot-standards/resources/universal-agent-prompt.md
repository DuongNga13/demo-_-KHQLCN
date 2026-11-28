# Universal Spring Boot Agent Prompt & Portability Guide

Tài liệu này hướng dẫn cách sao chép và nhúng bộ kỹ năng **`springboot-standards`** vào **bất kỳ dự án Spring Boot nào khác**, cũng như tích hợp với **mọi Coding Agent AI** trên thị trường (Antigravity, Cursor, Claude Code, Windsurf, GitHub Copilot, Roo Code, Aider, ChatGPT, v.v.).

---

## 1. Cách xuất và sử dụng bộ Skill cho Dự án Mới (Portability)

Để áp dụng toàn bộ quy chuẩn này cho một dự án Spring Boot mới, chỉ cần sao chép toàn bộ thư mục `.agents/skills/springboot-standards` vào thư mục gốc của dự án mới:

```bash
# Lệnh sao chép trên Linux / macOS / Git Bash:
cp -r .agents/skills/springboot-standards /path/to/target-project/.agents/skills/

# Lệnh sao chép trên Windows PowerShell:
Copy-Item -Path ".\.agents\skills\springboot-standards" -Destination "C:\path\to\target-project\.agents\skills\" -Recurse -Force
```

Mọi Coding Agent hỗ trợ chuẩn Agent Skill (như Antigravity) sẽ tự động phát hiện và kích hoạt bộ quy chuẩn này ngay khi bạn mở dự án.

---

## 2. File cấu hình sẵn cho các Coding Agent phổ biến

Dưới đây là nội dung sẵn sàng để copy-paste vào file cấu hình riêng của từng Agent:

### A. Đối với Cursor (`.cursorrules` hoặc `.cursor/rules/spring-boot.mdc`)
Tạo file `.cursorrules` ở thư mục gốc của dự án:
```markdown
# Spring Boot Enterprise Engineering Rules for Cursor

You are an expert Spring Boot software engineer. When writing, refactoring, or reviewing code in this project, you MUST strictly follow the standards defined in `.agents/skills/springboot-standards/SKILL.md`:

1. Strict 3-layer architecture: Controller -> Service (Interface + Impl) -> DAO (Interface + Impl). Service NEVER injects EntityManager or SimpleJpaRepository directly; only I{Entity}Dao.
2. Generic Hibernate DAO Hierarchy: Inherit IGenericDao -> IPaginationSortingDao, and HibernateGenericDao -> HibernatePaginationSortingDao. Use findByPk(id) for primary key lookups.
3. Defensive Service Programming: Log inputs (logger.info), validate ID (if id == null throw new ValidationException(ID_FIELD_CANNOT_BE_EMPTY)), look up via findByPk, check existence (throw ValidationException(NO_RECORD_WITH_SUCH_ID)), and return Map.of(STATUS, SUCCESS).
4. Map API Standardization: Provide @PostMapping("/delete") and @PostMapping("/update") accepting JSON Map bodies. Controllers and Services must return Map<String, String> formatted as {"status": "SUCCESS", "message": "..."}. Standardize /count to return Map<String, Object>. Preserve backward compatibility with @DeleteMapping("/{id}").
5. No Hardcoded Strings (Rule 8): 100% of messages, status codes, and keys MUST be centralized in `common.MessageConstants`.
6. Session Filters: Use @FilterDef and @Filter on entities and activate via session.enableFilter(...) before executing queries.
7. Testing: Only write/run tests when explicitly requested by the user. Verify build with `./mvnw clean test-compile`.
```

---

### B. Đối với Claude Code (`CLAUDE.md`)
Tạo file `CLAUDE.md` ở thư mục gốc của dự án:
```markdown
# Claude Code Project Guidelines - Spring Boot Enterprise Standards

- Architectural standard: Follow the guidelines in `.agents/skills/springboot-standards/SKILL.md`.
- Strict 3-Layer Isolation: Service calls only `I{Entity}Dao` interfaces; never inject EntityManager directly.
- Defensive Programming: Check ID != null, use `findByPk`, throw `ValidationException`, return `Map.of(STATUS, SUCCESS)`.
- Map API: Implement `@PostMapping("/delete")` and `@PostMapping("/update")` with JSON Map body alongside existing endpoints. Return `Map<String, String>` responses.
- Centralize all messages and exception strings in `package com.{company}.{project}.common.MessageConstants`.
- Never modify skills or write tests unless explicitly instructed by the user.
- Build verification: Run `./mvnw clean test-compile` to check compilation.
```

---

### C. Đối với Windsurf (`.windsurfrules`)
Tạo file `.windsurfrules` ở thư mục gốc:
```markdown
Strictly adhere to the Spring Boot architectural standards defined in `.agents/skills/springboot-standards/SKILL.md`.
Key constraints:
- Controller -> Service Interface -> Service Impl -> DAO Interface -> DAO Impl.
- Generic DAO: IGenericDao -> IPaginationSortingDao -> I{Entity}Dao.
- Defensive Service with findByPk and ValidationException.
- Map API standardization for delete, update, and count.
- Zero string literals in exception throws; import and use `MessageConstants`.
- Verification command: `./mvnw clean test-compile`.
```

---

### D. Đối với GitHub Copilot (`.github/copilot-instructions.md`)
Tạo file `.github/copilot-instructions.md`:
```markdown
When generating or refactoring Java Spring Boot code:
- Ensure 3-tier layering with Service & DAO Interfaces.
- Use Generic Hibernate DAO pattern with `findByPk(id)`.
- Apply defensive programming: check ID != null, throw ValidationException, return Map.of(STATUS, SUCCESS).
- Support Map request bodies for delete and update (@PostMapping("/delete"), @PostMapping("/update")).
- Centralize all message strings in MessageConstants.
```

---

## 3. Master Prompt dùng trực tiếp trong Chat (Dành cho mọi Agent)

Nếu bạn sử dụng bất kỳ AI Chat hoặc Web UI nào, hãy copy đoạn System Prompt dưới đây để yêu cầu Agent tuân thủ:

```text
Bạn là một chuyên gia cao cấp về Spring Boot. Khi bạn làm việc hoặc refactor codebase này, bạn bắt buộc phải tuân theo 8 nguyên tắc vàng sau:
1. Luôn tuân thủ kiến trúc phân tầng nghiêm ngặt (Controller -> Service Interface -> Service Impl -> DAO Interface -> DAO Impl). Service chỉ inject Interface DAO.
2. Áp dụng hệ thống Generic Hibernate DAO: IGenericDao -> IPaginationSortingDao và HibernateGenericDao -> HibernatePaginationSortingDao. Luôn dùng findByPk(id) để tra cứu khóa chính.
3. Lập trình phòng vệ tại tầng Service (Defensive Programming): Ghi log đầu vào (logger.info), kiểm tra ID bắt buộc (throw ValidationException(ID_FIELD_CANNOT_BE_EMPTY)), dùng findByPk, kiểm tra tồn tại (throw ValidationException(NO_RECORD_WITH_SUCH_ID)), và trả về Map.of(STATUS, SUCCESS).
4. Chuẩn hóa API theo Map: Thêm @PostMapping("/delete") và @PostMapping("/update") nhận JSON Map body; trả về Map<String, String> {"status": "SUCCESS", "message": "..."}; chuẩn hóa @GetMapping("/count") trả về Map<String, Object>; giữ song song @DeleteMapping("/{id}") để không làm gãy UI.
5. Không bao giờ hardcode chuỗi thông báo hay exception message; toàn bộ phải khai báo tập trung trong package common (MessageConstants.java).
6. Sử dụng Hibernate Session Filters: Khai báo @FilterDef và @Filter trên Entity và kích hoạt bằng session.enableFilter(...) trước khi truy vấn.
7. Đảm bảo toàn vẹn dữ liệu và phân tách file lưu trữ nhị phân (MinIO) với metadata trong database; áp dụng tăng version và xóa mềm (soft-delete).
8. Chỉ viết hoặc cập nhật unit test khi có yêu cầu trực tiếp từ tôi. Luôn kiểm tra biên dịch bằng ./mvnw clean test-compile.
```
