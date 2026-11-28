# 🤖 AI Agentic Coding Toolkit for Enterprise Spring Boot
### Bộ công cụ toàn diện: Skills, RAG Reference System, Ralph Loop Autonomous Execution & MCP AgentMemory

[![Spring Boot 3.3.4](https://img.shields.io/badge/Spring%20Boot-3.3.4-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java 21 LTS](https://img.shields.io/badge/Java-21%20LTS-orange.svg)](https://www.oracle.com/java/)
[![Model Context Protocol](https://img.shields.io/badge/Protocol-MCP-blue.svg)](https://modelcontextprotocol.io/)
[![Ralph Loop](https://img.shields.io/badge/Autonomous-Ralph%20Loop-purple.svg)](#3-ralph-loop-l%C3%A0-g%C3%AC)
[![Architecture](https://img.shields.io/badge/Standards-11%20Golden%20Rules-gold.svg)](#6-c%C3%A1ch-h%E1%BB%87-th%E1%BB%91ng-%C4%91ang-%C4%91%C6%B0%E1%BB%A3c-%C3%A1p-d%E1%BB%A5ng-trong-project-spring-boot-cbrn-system-backend)

Kho lưu trữ này chứa toàn bộ gói tài nguyên, tri thức chuyên gia, kịch bản tự hành và cấu hình giao thức chuẩn dành cho các **AI Coding Agent** (Google Antigravity, Cursor, Claude Code, GitHub Copilot,...), giúp tự động hóa quá trình phát triển, kiểm toán và tái cấu trúc hệ thống doanh nghiệp theo tiêu chuẩn cao nhất.

---

## 📑 Mục Lục

1. [Tổng Quan 4 Trụ Cột Công Nghệ](#1-t%E1%BB%95ng-quan-4-tr%E1%BB%A5-c%E1%BB%99t-c%C3%B4ng-ngh%E1%BB%87)
2. [Skill Là Gì?](#2-skill-l%C3%A0-g%C3%AC)
3. [RAG (Retrieval-Augmented Generation) Là Gì?](#3-rag-retrieval-augmented-generation-l%C3%A0-g%C3%AC)
4. [Ralph Loop Là Gì?](#4-ralph-loop-l%C3%A0-g%C3%AC)
5. [MCP (Model Context Protocol) Là Gì?](#5-mcp-model-context-protocol-l%C3%A0-g%C3%AC)
6. [Sơ Đồ Phối Hợp Hoạt Động (How They Work Together)](#6-s%C6%A1-%C4%91%E1%BB%93-ph%E1%BB%91i-h%E1%BB%A3p-ho%E1%BA%A1t-%C4%91%E1%BB%99ng-how-they-work-together)
7. [Ứng Dụng Thực Tế Trong Dự Án Spring Boot (`cbrn-system-backend`)](#7-%E1%BB%A9ng-d%E1%BB%A5ng-th%E1%BB%B1c-t%E1%BB%91-trong-d%E1%BB%B1-%C3%A1n-spring-boot-cbrn-system-backend)
8. [Cấu Trúc Thư Mục Gói Tài Nguyên](#8-c%E1%BA%A5u-tr%C3%BAc-th%C6%B0-m%E1%BB%A5c-g%C3%B3i-t%C3%A0i-nguy%C3%AAn)
9. [Hướng Dẫn Tích Hợp Vào Dự Án Mới](#9-h%C6%B0%E1%BB%9Bng-d%E1%BA%ABn-t%C3%ADch-h%E1%BB%A3p-v%C3%A0o-d%E1%BB%B1-%C3%A1n-m%E1%BB%9Bi)

---

## 1. Tổng Quan 4 Trụ Cột Công Nghệ

Một AI Coding Agent thông thường chỉ dựa vào dữ liệu huấn luyện sẵn (Pre-trained weights) sẽ gặp 4 vấn đề chí mạng khi lập trình ứng dụng doanh nghiệp:
1. **Ảo giác cú pháp (Hallucination):** Tự bịa đặt thư viện hoặc dùng sai phương thức không còn hỗ trợ.
2. **Quên ngữ cảnh (Context Rot):** Càng chat lâu, Agent càng quên các quy tắc kiến trúc đã thỏa thuận ban đầu.
3. **Mất kiểm soát (Runaway Agent):** Sửa lan man, phá vỡ các module khác mà không tự kiểm tra biên dịch.
4. **Mất trí nhớ dài hạn (No Long-term Memory):** Kết thúc phiên chat là mất hết tri thức về dự án.

Bộ công cụ này giải quyết triệt để 4 vấn đề trên thông qua **4 trụ cột công nghệ**:

| Thành phần | Giải quyết vấn đề | Bản chất kỹ thuật |
| :--- | :--- | :--- |
| **Skill** | Thiếu kỹ năng & quy chuẩn chuyên biệt | Đóng gói bộ hướng dẫn và quy tắc kiến trúc (`SKILL.md`) |
| **RAG** | Ảo giác cú pháp & thiếu tài liệu chuẩn | Tra cứu động vào 16 tài liệu kỹ thuật chuyên sâu (`references/`) |
| **Ralph Loop** | Suy thoái ngữ cảnh & code lỗi biên dịch | Vòng lặp tự hành State-on-Disk với Mandatory Build Gate |
| **MCP (AgentMemory)** | Mất trí nhớ giữa các phiên làm việc | Giao thức kết nối cơ sở dữ liệu tri thức dài hạn (`.agentmemory/`) |

---

## 2. Skill Là Gì?

### 2.1. Khái niệm
**Skill** là một gói tri thức chuyên môn hóa (Domain Knowledge & Capabilities Package) được thiết kế theo cấu trúc chuẩn mở, giúp AI Agent nắm bắt tức thì các tiêu chuẩn lập trình của một ngôn ngữ, framework hoặc dự án cụ thể.

### 2.2. Cấu trúc chuẩn của một Skill
Mỗi Skill là một thư mục độc lập bao gồm:
- **`SKILL.md` (Bắt buộc):** Chứa phần metadata (YAML frontmatter: `name`, `description`) và các chỉ dẫn hành vi chi tiết. Khi Agent phân tích yêu cầu, nó sẽ tự động đọc `SKILL.md` nếu bài toán liên quan.
- **`references/`:** Chứa các tài liệu kỹ thuật chi tiết làm kho tra cứu (Knowledge Base).
- **`resources/`:** Chứa code mẫu (Boilerplates), mẫu cấu hình, prompt templates.
- **`scripts/`:** Các kịch bản chạy tự động (PowerShell, Bash, Batch).

### 2.3. Các Skill có sẵn trong bộ công cụ này
1. **`springboot-standards`:** Bộ tiêu chuẩn kỹ thuật doanh nghiệp cho Spring Boot: 11 quy tắc vàng, cấu trúc package chuẩn, kiến trúc Generic Hibernate DAO, Session Filter, bảo mật AES-256, OpenAPI Swagger, MinIO.
2. **`cms-standards`:** Bộ tiêu chuẩn quản lý hệ thống đào tạo / Course Management System: JPA Specification, Postman integration test.
3. **`agentmemory-*` (17 skills):** Hệ sinh thái kỹ năng quản trị bộ nhớ: `recall`, `remember`, `lesson`, `handoff`, `recap`, `session-history`, `commit-context`.

---

## 3. RAG (Retrieval-Augmented Generation) Là Gì?

### 3.1. Khái niệm
**RAG (Truy xuất Tăng cường Tạo sinh)** trong lập trình cùng AI là cơ chế cho phép Agent **tra cứu trực tiếp vào kho tri thức chuyên sâu cục bộ** tại thời điểm cần viết code, thay vì phán đoán mơ hồ dựa trên trí nhớ chung.

### 3.2. RAG hoạt động như thế nào trong bộ công cụ này?
Trong thư mục `.agents/skills/springboot-standards/references/`, toolkit cung cấp sẵn **16 tài liệu kỹ thuật chi tiết**:
- `01-package-structure-and-layering.md`: Cấu trúc package chuẩn 3 tầng cách ly tuyệt đối.
- `02-generic-hibernate-dao-hierarchy.md`: Cây kế thừa `IGenericDao` ➔ `IPaginationSortingDao` ➔ `HibernateGenericDao`.
- `03-hibernate-session-filters-and-fiql.md`: Kỹ thuật unwrap Hibernate Session để kích hoạt Filter logic (Soft delete, Multi-tenant) và FIQL parser.
- `04-persistence-data-jpa-and-audit.md`: BaseAuditEntity, tự động ghi nhận `createdAt`, `updatedAt`, `createdBy`.
- `05-map-api-and-rest-standardization.md`: Chuẩn hóa Map API dạng key-value dynamic cho Frontend.
- `07-minio-document-and-soft-delete.md`: Xử lý lưu trữ tài liệu MinIO, mã hóa AES-256 nhị phân và tự động tăng phiên bản `v+1.0`.
- `10-security-rbac-and-encryption-standards.md`: Bảo mật phân quyền RBAC đa cấp qua `@PreAuthorize` và mã hóa cột cơ sở dữ liệu qua JPA `AttributeConverter`.
- `16-frontend-api-contract-and-map-spec.md`: Đặc tả hợp đồng API giao tiếp Frontend, định dạng lỗi chi tiết `validationErrors`.

**Cách Agent sử dụng RAG:**
Khi cần triển khai mã hóa AES cho một trường dữ liệu, Agent không tự bịa ra thuật toán mà mở file `references/10-security-rbac-and-encryption-standards.md` để đọc mẫu triển khai chuẩn `AesEncryptConverter`, copy mẫu code chuẩn từ `resources/boilerplates/AESUtil.java` và tích hợp vào dự án. Kết quả là code luôn đúng chuẩn 100%, không phát sinh lỗi tiềm ẩn.

---

## 4. Ralph Loop Là Gì?

### 4.1. Khái niệm
**Ralph Loop** là phương pháp luận và kỹ thuật điều hành AI Agent tự hành theo chu trình khép kín, cho phép Agent tự giải quyết các chuỗi công việc lớn (refactor toàn bộ project, xây dựng phân hệ nhiều tầng) một cách bền bỉ, an toàn qua đêm mà **không cần con người ngồi giám sát liên tục**.

### 4.2. 5 Nguyên Tắc Trụ Cột Bất Biến

```
               ┌──────────────────────────────────────────────┐
               │         1. Đọc Task PENDING từ prd.json      │
               └──────────────────────────────────────────────┘
                                      │
                                      ▼
               ┌──────────────────────────────────────────────┐
               │    2. Chỉ làm ĐÚNG 1 Task duy nhất / turn    │
               └──────────────────────────────────────────────┘
                                      │
                                      ▼
               ┌──────────────────────────────────────────────┐
               │   3. MANDATORY BUILD GATE (Lệnh kiểm tra)    │
               │      ./mvnw.cmd clean test-compile           │
               └──────────────────────────────────────────────┘
                                      │
                         ┌────────────┴────────────┐
                         │                         │
                     [Thất bại]                [Thành công]
                         │                         │
                         ▼                         ▼
               ┌───────────────────┐    ┌─────────────────────────────────┐
               │ Tự sửa lỗi tối đa │    │ 4. Atomic Git Commit per Task   │
               │ 3 lần thử         │    │    Cập nhật prd.json COMPLETED  │
               └───────────────────┘    └─────────────────────────────────┘
                                                   │
                                                   ▼
                                        [Còn task PENDING?]
                                         ├── Có ➔ Lặp lại vòng lặp
                                         └── Không ➔ In tín hiệu:
                                             RALPH_LOOP_COMPLETED
```

1. **State-on-Disk, Fresh Context:** Mọi trạng thái công việc được lưu trên đĩa cứng (`prd.json`, `progress.txt`, `git log`), **không phụ thuộc vào bộ nhớ phiên chat dài**, chống Context Rot triệt để.
2. **Single Atomic Task per Turn:** Mỗi vòng lặp Agent chỉ tập trung giải quyết đúng 1 Task đơn lẻ có độ ưu tiên cao nhất. Không làm gộp task.
3. **Mandatory Build Gate:** Trước khi kết thúc bất kỳ vòng lặp nào, bắt buộc phải chạy lệnh biên dịch (`./mvnw.cmd clean test-compile` với Java hoặc `dotnet build` với .NET). Tuyệt đối cấm commit code bị lỗi biên dịch.
4. **Atomic Git Commit per Task:** Mỗi task hoàn thành phải đi kèm đúng 1 commit Git rõ ràng.
5. **Exit Signal:** Khi tất cả task trong `prd.json` đạt `COMPLETED`, Agent in ra tín hiệu duy nhất `RALPH_LOOP_COMPLETED` để script dừng an toàn.

---

## 5. MCP (Model Context Protocol) Là Gì?

### 5.1. Khái niệm
**MCP (Model Context Protocol)** là giao thức chuẩn mở do Anthropic phát triển, hoạt động như một "cổng giao tiếp USB Type-C" cho các mô hình AI, giúp Agent kết nối an toàn với:
- **Công cụ (Tools):** Chạy lệnh, truy vấn database, thao tác file.
- **Tài nguyên (Resources):** Đọc log, API specs, schema.
- **Máy chủ bộ nhớ (Memory Server):** Lưu trữ và truy hồi kiến thức dài hạn.

### 5.2. MCP AgentMemory trong toolkit này
Toolkit tích hợp plugin **AgentMemory** (`rohitg00/agentmemory`) qua file cấu hình `config/mcp_config.json` và `.mcp.json`:
- **File lưu trữ cục bộ:** `.agentmemory/standalone.json` (cách ly tuyệt đối cho từng workspace).
- **Các công cụ MCP cốt lõi:**
  - `memory_recall`: Tra cứu tri thức, quy ước, quyết định kiến trúc đã đưa ra từ các phiên làm việc trước.
  - `memory_save`: Lưu các bài học, quyết định thiết kế quan trọng xuống bộ nhớ vĩnh viễn.
  - `memory_smart_search`: Tìm kiếm ngữ nghĩa kết hợp BM25 + Vector + Graph search.

---

## 6. Sơ Đồ Phối Hợp Hoạt Động (How They Work Together)

Khi nhận một yêu cầu phát triển hoặc refactor hệ thống:

```
                                  [ Yêu Cầu Người Dùng ]
                                             │
                                             ▼
                                  [ Kích hoạt Ralph Loop ]
                                (ralph.ps1 / Autonomous Loop)
                                             │
               ┌─────────────────────────────┼─────────────────────────────┐
               ▼                             ▼                             ▼
       [ MCP: AgentMemory ]       [ Skill: springboot-standards ]     [ File prd.json ]
        Tra cứu quyết định đã     Kích hoạt 11 Golden Rules,         Lấy Task PENDING
        lưu từ các phiên trước    cách ly tầng kiến trúc             ưu tiên cao nhất
               │                             │                             │
               └─────────────────────────────┼─────────────────────────────┘
                                             ▼
                                     [ AI Coding Agent ]
                                             │
                                 Tra cứu mẫu code chuyên sâu
                                             ▼
                                 [ RAG: references/*.md ]
                                 (Generic DAO, AES-256, MinIO,
                                  Hibernate Session Filter,...)
                                             │
                                             ▼
                                [ Sinh / Chỉnh Sửa Mã Nguồn ]
                                             │
                                             ▼
                             [ Mandatory Build Gate: mvnw/dotnet ]
                                             │
                            ┌────────────────┴────────────────┐
                            │                                 │
                        [Thành công]                      [Thất bại]
                            │                                 │
                            ▼                                 ▼
               [ Git Commit: feat(TASK-xxx) ]       [ Tự sửa lỗi trong turn ]
               [ Cập nhật prd.json & progress ]
                            │
                            ▼
              [ Kiểm tra Task tiếp theo / Exit ]
```

---

## 7. Ứng Dụng Thực Tế Trong Dự Án Spring Boot (`cbrn-system-backend`)

Bộ công cụ này đã được áp dụng trực tiếp để chuyển đổi và hoàn thiện 100% dự án máy chủ **CBRN Reconnaissance, Decontamination & Dispersion Backend** (`cbrn-system-backend`) thông qua **13 tasks tự hành liên tục**:

| Task ID | Nhiệm vụ thực hiện | Công nghệ áp dụng | Kết quả kiểm thử |
| :---: | :--- | :--- | :---: |
| **TASK-001** | Tạo cấu trúc Common Enterprise: `MessageConstants`, `ApiConstants`, `BaseAuditEntity`, `ValidationException`, `GlobalExceptionHandler` | Skill + RAG Ref 01, 03 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-002** | Xây dựng cây kế thừa Generic DAO: `IGenericDao`, `IPaginationSortingDao`, `HibernateGenericDao` với Session unwrap | Skill + RAG Ref 02 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-003** | Khai báo 13 Interface DAO chuyên biệt và triển khai Hibernate session filter | Skill + RAG Ref 03 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-004** | Thay thế toàn bộ Lombok bằng POJO Getters/Setters để khắc phục lỗi compiler Java 26 TypeTag | Ralph Loop Build Gate | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-005** | Thiết lập lớp Service phòng vệ (Defensive Service): kiểm tra null, validate đầu vào, bọc transaction | Skill + RAG Ref 04 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-006** | Chuẩn hóa toàn bộ 13 REST API Controller theo Map API & ResponseUtil | Skill + RAG Ref 05 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-007** | Khử hardcode tuyệt đối 100%, thay thế chuỗi cứng bằng `MessageConstants` & `ApiConstants` | Skill + RAG Ref 09 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-008** | Cấu hình OpenAPI 3.0 Swagger UI với xác thực Bearer JWT và Basic Auth whitelist | Skill + RAG Ref 05 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-009** | Xây dựng 6 tiện ích kỹ thuật chuẩn: `AESUtil`, `DateTimeUtil`, `FileUtil`, `StringUtil`, `SecurityUtil`, `RoleConstants` | Skill + RAG Ref 11 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-010** | Triển khai mã hóa dữ liệu nhạy cảm AES-256 PBKDF2 qua JPA `AesEncryptConverter` | Skill + RAG Ref 10 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-011** | Chuẩn hóa phân quyền RBAC `@PreAuthorize(RoleConstants.HAS_...)` và Swagger tags trên toàn bộ REST layer | Skill + RAG Ref 10 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-012** | Tích hợp dịch vụ quản lý tài liệu MinIO với mã hóa AES nhị phân, tự động versioning `v+1.0` và soft delete | Skill + RAG Ref 12 | `./mvnw.cmd clean test-compile` (PASS) |
| **TASK-013** | Chuẩn hóa hợp đồng tích hợp Frontend (`FRONTEND_API_CONTRACT.md`), bóc tách chi tiết `validationErrors` theo từng trường | Skill + RAG Ref 16 | `./mvnw.cmd clean test-compile` (PASS) |

---

## 8. Cấu Trúc Thư Mục Gói Tài Nguyên

```text
agentic-springboot-toolkit/
├── README.md                           # Tài liệu tổng quan kiến trúc và hướng dẫn sử dụng
├── AGENTS.md                           # Quy tắc chỉ dẫn AI Agent cấp Workspace
├── .mcp.json                           # Cấu hình máy chủ MCP AgentMemory
├── .gitignore                          # Loại bỏ node_modules và file tạm
│
├── .agents/
│   ├── rules/
│   │   ├── ralph-loop.md               # Quy chế điều hành tự hành Ralph Loop
│   │   └── AGENTS.md                   # Quy chuẩn ghi nhớ AgentMemory
│   │
│   ├── skills/
│   │   ├── springboot-standards/       # Bộ Skill tiêu chuẩn Spring Boot Enterprise
│   │   │   ├── SKILL.md                # File khai báo kỹ năng chính
│   │   │   ├── references/             # Kho tri thức RAG (16 tài liệu kỹ thuật chi tiết)
│   │   │   └── resources/
│   │   │       ├── boilerplates/       # 15+ code mẫu Java sạch chuẩn Enterprise
│   │   │       ├── prompts/            # Prompt mẫu cho kiểm toán và tái cấu trúc
│   │   │       └── ralph/              # Kịch bản thực thi Ralph Loop (PowerShell, Bash)
│   │   │
│   │   └── cms-standards/              # Bộ Skill tiêu chuẩn Course Management System
│   │       ├── SKILL.md
│   │       ├── references/             # Tài liệu RAG JPA Specification & MinIO
│   │       └── scripts/
│   │
│   └── plugins/
│       └── agentmemory/                # Plugin & MCP cấu hình AgentMemory
│           ├── plugin.json
│           ├── mcp_config.json
│           ├── package.json
│           └── skills/                 # 17 skills quản lý bộ nhớ dài hạn
│
├── config/
│   ├── mcp_config.json                 # Cấu hình MCP server độc lập
│   └── standalone.json.template        # Template cơ sở dữ liệu AgentMemory
│
└── examples/
    ├── prd.json                        # Mẫu file phân rã 13 tasks tự hành của dự án CBRN
    ├── progress.txt                    # Mẫu nhật ký tiến độ thực thi Ralph Loop
    ├── PROMPT.md                       # Mẫu prompt lệnh khởi động Agent tự hành
    └── FRONTEND_API_CONTRACT.md        # Mẫu hợp đồng API RESTful chuẩn hóa
```

---

## 9. Hướng Dẫn Tích Hợp Vào Dự Án Mới

### Bước 1: Sao chép thư mục `.agents` và file cấu hình
Sao chép thư mục `.agents`, file `AGENTS.md` và `.mcp.json` vào thư mục gốc của dự án Spring Boot mới của bạn.

### Bước 2: Thiết lập file điều hành Ralph Loop
1. Sao chép `examples/prd.json`, `examples/progress.txt`, `examples/PROMPT.md` vào thư mục gốc dự án.
2. Sửa danh sách các task trong `prd.json` theo yêu cầu tính năng của dự án mới.

### Bước 3: Kích hoạt Agent tự hành
- **Cách 1 (Chạy qua kịch bản tự động PowerShell):**
  ```powershell
  .\.agents\skills\springboot-standards\resources\ralph\ralph.ps1 -MaxIterations 20
  ```
- **Cách 2 (Yêu cầu trực tiếp trong phiên chat với Agent):**
  > *"Hãy chạy chế độ Ralph Loop để giải quyết lần lượt các task trong `prd.json` theo đúng tiêu chuẩn trong `springboot-standards`."*

Agent sẽ tự động đọc từng task, tra cứu kiến thức qua RAG, viết code theo đúng chuẩn, tự chạy kiểm tra biên dịch, commit vào git và cập nhật tiến độ cho đến khi toàn bộ bài toán hoàn thành.
"# KHQLCN" 
"# KHQLCN" 
