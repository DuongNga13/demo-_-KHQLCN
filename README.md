# Backend Hệ Thống Quản Lý Khoa Học & Công Nghệ (VJU)

RESTful API Backend cho hệ thống **Quản lý Khoa học & Công nghệ** Trường Đại học Việt Nhật (VJU), xây dựng bằng **Spring Boot** và kết nối cơ sở dữ liệu **MySQL**.

---

## 1. Công nghệ sử dụng

- **Ngôn ngữ & Framework:** Java 21+, Spring Boot 4.1.2
- **Truy cập dữ liệu:** Spring Data JPA, Hibernate ORM 7
- **Cơ sở dữ liệu:** MySQL 8.4 (Database: `QLKHCN`, cổng `3306`)
- **Build tool:** Maven (`mvnw` / `mvnw.cmd`)
- **Cổng mặc định:** `8080` (`http://localhost:8080/api/v1`)

---

## 2. Cấu trúc mã nguồn

```text
D:\Final_Web\
├── src\
│   ├── main\
│   │   ├── java\com\example\final_web\
│   │   │   ├── common\          # Hằng số API (APIConstants), MessageConstants, ApiResponse, PageResponse, Exception
│   │   │   ├── config\          # Cấu hình CORS, Database, MinIO, OpenAPI, Security, DataInitializer (seed DB)
│   │   │   ├── dao\             # Các DAO CRUD & Custom DAO truy vấn động
│   │   │   ├── dto\             # Request DTO, Response DTO & Filter DTO
│   │   │   ├── entity\          # JPA Entities ánh xạ các bảng trong MySQL (QLKHCN)
│   │   │   ├── hibernateDao\    # BaseHibernateDaoImpl dùng chung cho Hibernate Session
│   │   │   ├── repository\      # Spring Data JPA Repositories
│   │   │   ├── rest\            # REST Controllers (/api/v1/*)
│   │   │   └── service\         # Service interfaces & implementations (service/impl)
│   │   └── resources\
│   │       └── application.properties   # Cấu hình kết nối MySQL, Hibernate, JPA
│   └── test\                    # Kiểm thử Spring Boot
├── data.sql                     # Script dữ liệu mẫu SQL
├── pom.xml                      # Khai báo dependencies và cấu hình Maven
├── mvnw / mvnw.cmd              # Maven Wrapper
└── README.md                    # Tài liệu dự án
```

---

## 3. Các nhóm API chính (`/api/v1`)

| Nhóm API | Base Path | Chức năng chính |
| :--- | :--- | :--- |
| **Xác thực (`AuthRest`)** | `/api/v1/auth` | Đăng nhập, Google Login, Quên mật khẩu/OTP, Đổi mật khẩu, Hồ sơ cá nhân |
| **Người dùng & Phân quyền (`UserRest`)** | `/api/v1/users` | CRUD tài khoản, khóa/mở khóa, phân quyền theo từng phân hệ |
| **Tổng quan (`DashboardRest`)** | `/api/v1/dashboard` | Thống kê KPI tổng quan, CRUD công việc sắp tới hạn |
| **Học phần (`CourseRest`)** | `/api/v1/courses` | CRUD danh mục học phần giảng dạy |
| **Sinh viên (`StudentRest`)** | `/api/v1/students` | CRUD hồ sơ sinh viên |
| **Công bố khoa học (`ScientificPublicationRest`)** | `/api/v1/publications` | CRUD bài báo, tạp chí, hội thảo, minh chứng |
| **Đề tài nghiên cứu (`ResearchProjectRest`)** | `/api/v1/projects` | CRUD đề tài NCKH sinh viên & giảng viên, gửi phê duyệt |
| **Hướng dẫn (`GuidanceAssignmentRest`)** | `/api/v1/guidance` | CRUD phân công hướng dẫn Cao học & Đại học |
| **Nghiên cứu sinh (`DoctoralCandidateRest`)** | `/api/v1/candidates` | CRUD hồ sơ nghiên cứu sinh Tiến sĩ |
| **Giảng viên (`LecturerProfileRest`)** | `/api/v1/lecturers` | Lý lịch khoa học giảng viên & chứng chỉ sư phạm |
| **Hội thảo quốc tế (`InternationalConferenceRest`)** | `/api/v1/conferences` | CRUD hội thảo quốc tế |
| **Thông báo (`NotificationRest`)** | `/api/v1/notifications` | Danh sách thông báo, đánh dấu đã đọc |

---

## 4. Hướng dẫn chạy Backend trên Localhost

### Yêu cầu
- **Java JDK 21+** (đã thiết lập biến môi trường `JAVA_HOME`)
- **MySQL 8.4** đang chạy trên cổng `3306` (cấu hình trong `src/main/resources/application.properties`)

### Khởi chạy
```powershell
cd D:\Final_Web
.\mvnw.cmd spring-boot:run
```

Backend sẽ lắng nghe tại **`http://localhost:8080`**.

---

## 5. Tài khoản Demo được khởi tạo sẵn

| Vai trò | Tên đăng nhập | Mật khẩu |
| :--- | :--- | :--- |
| **Admin** | `admin` | `password123` |
| **Lecturer** | `teacher` | `password123` |
| **Student** | `student` | `password123` |
