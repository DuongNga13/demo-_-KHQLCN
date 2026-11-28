# Hệ Thống Quản Lý Khoa Học & Công Nghệ (VJU)

Cổng thông tin **Quản lý Khoa học & Công nghệ** phục vụ Trường Đại học Việt Nhật (VJU) — hỗ trợ quản lý tập trung các hoạt động nghiên cứu khoa học, công bố quốc tế, đề tài các cấp, hướng dẫn học viên/sinh viên, nghiên cứu sinh, hồ sơ giảng viên, hội thảo quốc tế và phân quyền người dùng theo vai trò.

---

## 1. Kiến trúc & Công nghệ

| Thành phần | Công nghệ sử dụng | Cổng mặc định |
| :--- | :--- | :--- |
| **Backend REST API** | Java 21+, Spring Boot 4.1.2, Spring Data JPA, Hibernate ORM 7 | `8080` (`http://localhost:8080`) |
| **Database** | MySQL 8.4 (Database: `QLKHCN`) | `3306` |
| **Frontend Web** | React 19, React Router, TypeScript, Vite 8, Tailwind CSS | `8081` (`http://localhost:8081`) |
| **Proxy & Kết nối** | H3 / Nitro Reverse Proxy (`/api/v1/*` → `http://localhost:8080`) | `8081` → `8080` |

---

## 2. Các phân hệ chức năng chính

1. **Xác thực & Tài khoản (`Auth`)**
   - Đăng nhập phân cổng theo vai trò: **Quản trị viên (`Admin`)**, **Giảng viên (`Lecturer`)**, **Sinh viên (`Student`)**.
   - Hỗ trợ đăng nhập Google Workspace, Quên mật khẩu / Xác thực OTP / Đặt lại mật khẩu, Đổi mật khẩu và Cập nhật hồ sơ cá nhân.
2. **Tổng quan KH&CN (`Overview`)**
   - Theo dõi các công việc sắp tới hạn, lọc theo trạng thái và cập nhật tiến độ xử lý.
3. **Quản lý Học phần (`Courses`)**
   - Quản lý danh sách học phần giảng dạy bậc Đại học và Thạc sĩ theo năm học.
4. **Công bố Khoa học (`Publications`)**
   - Quản lý bài báo tạp chí quốc tế/trong nước, hội thảo, mã ISSN/DOI, kinh phí hỗ trợ và minh chứng.
5. **Hướng dẫn Cao học & Đại học (`Guidance`)**
   - Theo dõi phân công hướng dẫn luận văn Thạc sĩ, đồ án/khóa luận Đại học, tiến độ và lịch bảo vệ.
6. **Đề tài NCKH Sinh viên & Đề tài Giảng viên (`Research Projects`)**
   - Quản lý mã đề tài, chủ nhiệm, thành viên, đơn vị chủ trì, thời gian thực hiện, xếp loại và nghiệm thu.
7. **Nghiên cứu sinh (`Doctoral Candidates`)**
   - Quản lý hồ sơ nghiên cứu sinh Tiến sĩ, tên đề tài luận án, khóa đào tạo và giảng viên hướng dẫn.
8. **Lý lịch Khoa học & Chứng chỉ Sư phạm (`Lecturers`)**
   - Quản lý học hàm/học vị, chứng chỉ ngoại ngữ/CNTT, số sách/đề tài, hộ chiếu công tác và các chứng chỉ nghiệp vụ sư phạm.
9. **Hội thảo Quốc tế (`Conferences`)**
   - Theo dõi hạn nộp bài, thời gian/địa điểm tổ chức và trạng thái phê duyệt tham dự.
10. **Quản lý Tài khoản, Phân quyền & Thông báo (`Users & Notifications`)**
    - Quản lý tài khoản (Hoạt động / Tạm khóa), phân quyền chi tiết `Thêm / Sửa / Xóa` theo từng phân hệ và thông báo hệ thống.
    - Hỗ trợ đa ngôn ngữ (**Tiếng Việt / Tiếng Anh / Tiếng Nhật**).

---

## 3. Cấu trúc mã nguồn

```text
D:\Final_Web\
├── src\main\java\com\example\final_web\     # Mã nguồn Backend (Spring Boot)
│   ├── common\                              # Hằng số API, thông báo, ApiResponse, PageResponse, Exception
│   ├── config\                              # Cấu hình CORS, Database, MinIO, Security, DataInitializer (seed DB)
│   ├── dao\                                 # Các DAO CRUD & Custom DAO truy vấn động
│   ├── dto\                                 # Request/Response DTO & Filter DTO
│   ├── entity\                              # JPA Entities ánh xạ các bảng MySQL (QLKHCN)
│   ├── hibernateDao\                        # BaseHibernateDaoImpl dùng chung cho Hibernate Session
│   ├── repository\                          # Spring Data JPA Repositories
│   ├── rest\                                # REST Controllers (/api/v1/*)
│   └── service\                             # Service interfaces & implementations (service/impl)
├── src\main\resources\
│   └── application.properties               # Cấu hình kết nối MySQL, Hibernate, port server
│
├── Web_QLKHCN\figma-design-code-4da\        # Mã nguồn Frontend (React + Vite + TypeScript)
│   ├── app\
│   │   ├── components\
│   │   │   ├── crud\                        # Component bảng dùng chung (TableList, ModalForm, DeleteConfirm)
│   │   │   ├── dashboard\                   # DashboardPage, dữ liệu mẫu fallback & icon
│   │   │   └── login\                       # LoginPage (đăng nhập, chọn vai trò, quên mật khẩu/OTP)
│   │   ├── hooks\
│   │   │   ├── useApiCrud.ts                # Hook đồng bộ CRUD với REST API + cache localStorage
│   │   │   └── useCrud.ts                   # Hook CRUD cục bộ
│   │   ├── i18n\                            # Bộ từ điển đa ngôn ngữ (Việt / Anh / Nhật)
│   │   ├── routes\                          # Định nghĩa route React Router
│   │   ├── services\
│   │   │   ├── apiClient.ts                 # HTTP Client chuẩn hóa gọi /api/v1/* kèm Bearer token
│   │   │   ├── authService.ts               # Xác thực, OTP, đổi mật khẩu, cập nhật hồ sơ
│   │   │   ├── dashboardApiService.ts       # Ánh xạ DTO & gọi API CRUD cho toàn bộ phân hệ
│   │   │   └── permissionService.ts         # Quản lý phân quyền theo vai trò & tài khoản
│   │   └── styles\                          # CSS giao diện Login & Dashboard
│   ├── server\
│   │   ├── middleware\auth.ts               # Middleware kiểm soát route máy chủ Nitro
│   │   └── routes\api\v1\[...slug].ts       # Reverse proxy chuyển tiếp /api/v1/* sang Backend :8080
│   ├── package.json
│   └── vite.config.ts
│
├── pom.xml                                  # Cấu hình Maven & dependencies Spring Boot
├── start-all.bat / start-all.ps1            # Script khởi động nhanh MySQL + Backend + Frontend
├── stop-all.bat / stop-all.ps1              # Script dừng các tiến trình trên cổng 8080 & 8081
└── README.md                                # Tài liệu mô tả dự án
```

---

## 4. Hướng dẫn cài đặt & khởi chạy Localhost

### Yêu cầu môi trường
- **Java JDK 21+** (đã cấu hình `JAVA_HOME`)
- **MySQL Server 8.4** chạy trên cổng `3306` (Database `QLKHCN` tự động tạo nếu chưa có)
- **Node.js v22.14+** và **pnpm**

### Cách 1: Khởi động tự động 1-Click
Nhấp đúp vào file `start-all.bat` tại thư mục gốc `D:\Final_Web` (hoặc chạy `.\start-all.ps1` trong PowerShell).
Hệ thống sẽ tự động bật MySQL, khởi chạy Backend (`8080`), Frontend (`8081`) và mở trình duyệt tại `http://localhost:8081`.

Để tắt hệ thống, chạy `stop-all.bat` hoặc `.\stop-all.ps1`.

### Cách 2: Khởi động thủ công từng phần
- **Chạy Backend (Port 8080):**
  ```powershell
  cd D:\Final_Web
  .\mvnw.cmd spring-boot:run
  ```
- **Chạy Frontend (Port 8081):**
  ```powershell
  cd D:\Final_Web\Web_QLKHCN\figma-design-code-4da
  pnpm dev --port 8081
  ```

---

## 5. Tài khoản Demo mặc định

| Vai trò | Tên đăng nhập | Mật khẩu |
| :--- | :--- | :--- |
| **Quản trị viên** | `admin` | `password123` |
| **Giảng viên** | `teacher` | `password123` |
| **Sinh viên** | `student` | `password123` |
