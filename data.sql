CREATE DATABASE KHQLSV;
USE KHQLSV;

-- Bảng 1: Users
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Lecturer', 'Student') NOT NULL,
    avatar_url VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bảng 2: Students (Đã mở rộng cohort lên VARCHAR(50))
CREATE TABLE students (
    student_code VARCHAR(20) PRIMARY KEY,
    user_id INT NOT NULL,
    class_name VARCHAR(50) NOT NULL,
    cohort VARCHAR(50) NOT NULL,
    major VARCHAR(100) NOT NULL,
    schedule_info TEXT,
    gpa DECIMAL(3, 2) CHECK (gpa >= 0.00 AND gpa <= 4.00),
    graduation_requirements ENUM('Đã đạt', 'Chưa đạt', 'Đang chờ duyệt') DEFAULT 'Đang chờ duyệt',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bảng 3: Courses
CREATE TABLE courses (
    course_code VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(150) NOT NULL,
    evaluation_notes TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bảng 4: Research Projects (Đã sửa ENUM thêm 'Đề tài cấp Trường/Bộ')
CREATE TABLE research_projects (
    project_id INT AUTO_INCREMENT PRIMARY KEY,
    project_title VARCHAR(255) NOT NULL,
    research_field VARCHAR(100) NOT NULL,
    lead_researcher_id INT,
    member_list TEXT,
    project_type ENUM('NCKH Sinh viên', 'Khóa luận Đại học', 'Luận văn Cao học', 'Đề tài cấp Trường', 'Đề tài cấp Trường/Bộ') NOT NULL,
    status ENUM('Đang thực hiện', 'Đã nộp', 'Đã nghiệm thu', 'Cần chỉnh sửa') NOT NULL DEFAULT 'Đang thực hiện',
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    attachment_urls TEXT,
    FOREIGN KEY (lead_researcher_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bảng 5: Guidance Assignments
CREATE TABLE guidance_assignments (
    assignment_id INT AUTO_INCREMENT PRIMARY KEY,
    advisor_id INT NOT NULL,
    student_code VARCHAR(20) NOT NULL,
    project_id INT,
    course_code VARCHAR(20),
    guidance_type ENUM('Hướng dẫn Cao học', 'Hướng dẫn Đại học') NOT NULL,
    deadline DATE,
    progress INT CHECK (progress BETWEEN 0 AND 100),
    score DECIMAL(4, 2),
    evaluation_notes TEXT,
    FOREIGN KEY (advisor_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (student_code) REFERENCES students(student_code) ON DELETE CASCADE,
    FOREIGN KEY (project_id) REFERENCES research_projects(project_id) ON DELETE SET NULL,
    FOREIGN KEY (course_code) REFERENCES courses(course_code) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- ============================================================
-- 3. INSERT DỮ LIỆU MẪU (20 BẢN GHI/BẢNG)
-- ============================================================

-- BẢNG 1: USERS
INSERT INTO users (user_id, username, email, password_hash, full_name, role, avatar_url) VALUES
(1, 'admin_sys', 'admin.sys@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.81c8.1.1.1', 'Nguyễn Văn Quản Trị', 'Admin', 'https://avatar.cdn/admin1.jpg'),
(2, 'admin_sub', 'admin.sub@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.81c8.1.1.2', 'Trần Thị Admin', 'Admin', 'https://avatar.cdn/admin2.jpg'),
(3, 'lecturer_hung', 'hung.pv@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.82c8.2.2.2', 'PGS.TS. Phạm Văn Hùng', 'Lecturer', 'https://avatar.cdn/hungpv.jpg'),
(4, 'lecturer_lan', 'lan.nt@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.83c8.3.3.3', 'TS. Nguyễn Thị Lan', 'Lecturer', 'https://avatar.cdn/lannt.jpg'),
(5, 'lecturer_cuong', 'cuong.nd@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.84c8.4.4.4', 'GS.TS. Nguyễn Đắc Cường', 'Lecturer', 'https://avatar.cdn/cuongnd.jpg'),
(6, 'lecturer_minh', 'minh.lt@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.85c8.5.5.5', 'TS. Lê Tuấn Minh', 'Lecturer', 'https://avatar.cdn/minhlt.jpg'),
(7, 'lecturer_thao', 'thao.vv@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.86c8.6.6.6', 'PGS.TS. Vũ Vân Thảo', 'Lecturer', 'https://avatar.cdn/thaovv.jpg'),
(8, 'lecturer_khoa', 'khoa.dd@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.87c8.7.7.7', 'TS. Đỗ Đăng Khoa', 'Lecturer', 'https://avatar.cdn/khoadd.jpg'),
(9, 'student_anh', 'anh.nv21@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.88c8.8.8.8', 'Nguyễn Văn Anh', 'Student', 'https://avatar.cdn/nvanh.jpg'),
(10, 'student_mai', 'mai.pt22@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.89c8.9.9.9', 'Phan Thị Mai', 'Student', 'https://avatar.cdn/ptmai.jpg'),
(11, 'student_dung', 'dung.le20@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.90c8.0.0.0', 'Lê Quốc Dũng', 'Student', 'https://avatar.cdn/lqdung.jpg'),
(12, 'student_hoa', 'hoa.hoang21@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.91c8.1.1.1', 'Hoàng Thị Hoa', 'Student', 'https://avatar.cdn/hthoa.jpg'),
(13, 'student_tuan', 'tuan.bui22@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.92c8.2.2.2', 'Bùi Anh Tuấn', 'Student', 'https://avatar.cdn/batuan.jpg'),
(14, 'student_linh', 'linh.do21@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.93c8.3.3.3', 'Đỗ Mỹ Linh', 'Student', 'https://avatar.cdn/dmlinh.jpg'),
(15, 'student_khanh', 'khanh.nam20@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.94c8.4.4.4', 'Vũ Nam Khánh', 'Student', 'https://avatar.cdn/vnkhanh.jpg'),
(16, 'student_vy', 'vy.tran22@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.95c8.5.5.5', 'Trần Thảo Vy', 'Student', 'https://avatar.cdn/ttvy.jpg'),
(17, 'student_son', 'son.dang21@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.96c8.6.6.6', 'Đặng Hải Sơn', 'Student', 'https://avatar.cdn/dhson.jpg'),
(18, 'student_trang', 'trang.ngo23@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.97c8.7.7.7', 'Ngô Thu Trang', 'Student', 'https://avatar.cdn/nttrang.jpg'),
(19, 'student_phong', 'phong.vo22@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.98c8.8.8.8', 'Võ Thanh Phong', 'Student', 'https://avatar.cdn/vtphong.jpg'),
(20, 'student_yen', 'yen.ha21@vju.ac.vn', '$2a$12$eImiTXuWVxfM37uY4JANjOL.99c8.9.9.9', 'Hà Hải Yến', 'Student', 'https://avatar.cdn/hhyen.jpg');

-- BẢNG 2: STUDENTS
INSERT INTO students (student_code, user_id, class_name, cohort, major, schedule_info, gpa, graduation_requirements) VALUES
('21020001', 9, 'K15-CNTT', 'Khóa 2021-2025', 'Công nghệ Thông tin', 'Thứ 2: Phòng 402 (08h-11h)', 3.65, 'Đã đạt'),
('22020055', 10, 'K16-KHMT', 'Khóa 2022-2026', 'Khoa học Máy tính', 'Thứ 3: Phòng 101 (09h-12h)', 3.20, 'Đang chờ duyệt'),
('20021102', 11, 'CH2023-CS', 'Khóa Cao học 2023-2025', 'Khoa học Máy tính (Cao học)', 'Thứ 7: Phòng 305 (08h-17h)', 3.85, 'Đã đạt'),
('21020002', 12, 'K15-CNTT', 'Khóa 2021-2025', 'Công nghệ Thông tin', 'Thứ 4: Phòng Lab 2 (13h-16h)', 3.10, 'Đã đạt'),
('22020056', 13, 'K16-KHMT', 'Khóa 2022-2026', 'Khoa học Máy tính', 'Thứ 5: Phòng 204 (08h-11h)', 2.95, 'Chưa đạt'),
('21020003', 14, 'K15-HTTT', 'Khóa 2021-2025', 'Hệ thống Thông tin', 'Thứ 2: Phòng 301 (13h-16h)', 3.78, 'Đã đạt'),
('20021103', 15, 'CH2023-SE', 'Khóa Cao học 2023-2025', 'Kỹ thuật Phần mềm (Cao học)', 'Thứ 7: Phòng 401 (08h-17h)', 3.90, 'Đã đạt'),
('22020057', 16, 'K16-CNTT', 'Khóa 2022-2026', 'Công nghệ Thông tin', 'Thứ 6: Phòng Lab 1 (14h-17h)', 3.42, 'Đang chờ duyệt'),
('21020004', 17, 'K15-KHMT', 'Khóa 2021-2025', 'Khoa học Máy tính', 'Thứ 3: Phòng 405 (08h-11h)', 3.50, 'Đã đạt'),
('23020010', 18, 'K17-CNTT', 'Khóa 2023-2027', 'Công nghệ Thông tin', 'Thứ 2: Phòng 102 (09h-12h)', 3.15, 'Chưa đạt'),
('22020058', 19, 'K16-HTTT', 'Khóa 2022-2026', 'Hệ thống Thông tin', 'Thứ 4: Phòng 202 (13h-16h)', 2.80, 'Chưa đạt'),
('21020005', 20, 'K15-CNTT', 'Khóa 2021-2025', 'Công nghệ Thông tin', 'Thứ 5: Phòng Lab 3 (08h-11h)', 3.60, 'Đã đạt'),
('21020006', 9, 'K15-HTTT', 'Khóa 2021-2025', 'Hệ thống Thông tin', 'Thứ 3: Phòng 201 (13h-16h)', 3.30, 'Đã đạt'),
('22020059', 10, 'K16-CNTT', 'Khóa 2022-2026', 'Công nghệ Thông tin', 'Thứ 6: Phòng 303 (08h-11h)', 3.05, 'Đang chờ duyệt'),
('20021104', 11, 'CH2023-CS', 'Khóa Cao học 2023-2025', 'Khoa học Máy tính (Cao học)', 'Chủ nhật: Phòng 501 (08h-17h)', 3.70, 'Đã đạt'),
('21020007', 12, 'K15-KHMT', 'Khóa 2021-2025', 'Khoa học Máy tính', 'Thứ 2: Phòng Lab 4 (13h-16h)', 3.88, 'Đã đạt'),
('22020060', 13, 'K16-HTTT', 'Khóa 2022-2026', 'Hệ thống Thông tin', 'Thứ 4: Phòng 105 (08h-11h)', 3.12, 'Chưa đạt'),
('21020008', 14, 'K15-CNTT', 'Khóa 2021-2025', 'Công nghệ Thông tin', 'Thứ 5: Phòng 402 (13h-16h)', 3.45, 'Đã đạt'),
('23020011', 15, 'K17-KHMT', 'Khóa 2023-2027', 'Khoa học Máy tính', 'Thứ 6: Phòng 201 (09h-12h)', 2.90, 'Chưa đạt'),
('20021105', 16, 'CH2023-SE', 'Khóa Cao học 2023-2025', 'Kỹ thuật Phần mềm (Cao học)', 'Thứ 7: Phòng 302 (08h-17h)', 3.92, 'Đã đạt');

-- BẢNG 3: COURSES
INSERT INTO courses (course_code, course_name, evaluation_notes) VALUES
('INT3306', 'Phát triển Hệ thống Web', 'Đánh giá qua bài tập lớn và đồ án cuối kỳ.'),
('INT3401', 'Nhập môn Trí tuệ Nhân tạo', 'Thi viết kết hợp báo cáo thực hành mô hình AI.'),
('INT7001', 'Phương pháp Nghiên cứu Khoa học Nâng cao', 'Dành cho Cao học, yêu cầu nộp 1 draft bài báo.'),
('INT3110', 'Cơ sở dữ liệu nâng cao', 'Đánh giá qua tối ưu hóa câu truy vấn và đồ án CSDL.'),
('INT3202', 'Lập trình Hướng đối tượng', 'Thực hành viết mã nguồn Java/C++ và bài thi lập trình.'),
('INT3308', 'Phân tích và Thiết kế Hệ thống', 'Nộp tài liệu thiết kế UML và bảo vệ đề án nhóm.'),
('INT3405', 'Học máy chuyên sâu (Deep Learning)', 'Yêu cầu huấn luyện mô hình Neural Network và nộp báo cáo.'),
('INT3501', 'An toàn và Bảo mật Thông tin', 'Thực hành thử nghiệm lỗ hổng bảo mật và bài thi lý thuyết.'),
('INT3602', 'Xử lý Ngôn ngữ Tự nhiên', 'Xây dựng ứng dụng Chatbot hoặc phân tích cảm xúc văn bản.'),
('INT3704', 'Thị giác Máy tính (Computer Vision)', 'Đánh giá qua bài tập nhận diện khuôn mặt và vật thể.'),
('INT7002', 'Kiến trúc Phần mềm Nâng cao', 'Dành cho Cao học, phân tích các mẫu thiết kế Microservices.'),
('INT3309', 'Đồ án Công nghệ Phần mềm', 'Xây dựng sản phẩm phần mềm hoàn chỉnh theo quy trình Agile.'),
('INT3105', 'Mạng máy tính', 'Thi trắc nghiệm và thực hành cấu hình mạng trên Cisco Packet Tracer.'),
('INT3209', 'Lập trình Thiết bị Di động', 'Phát triển ứng dụng Android/iOS.'),
('INT3412', 'Khai phá Dữ liệu Big Data', 'Xử lý tập dữ liệu lớn bằng PySpark và Hadoop.'),
('INT7003', 'Chuyên đề Trí tuệ Nhân tạo Ứng dụng', 'Dành cho Cao học, báo cáo các nghiên cứu báo quốc tế mới nhất.'),
('INT3311', 'Quản lý Dự án Phần mềm', 'Lập kế hoạch tiến độ, quản lý rủi ro và chi phí dự án.'),
('INT3505', 'Điện toán Đám mây (Cloud Computing)', 'Triển khai hạ tầng ứng dụng trên AWS/GCP.'),
('INT3801', 'Hệ thống Nhúng và IoT', 'Thiết kế hệ thống phần cứng điều khiển thiết bị qua Internet.'),
('INT3900', 'Khóa luận Tốt nghiệp', 'Đánh giá độc lập bởi Hội đồng chấm khóa luận tốt nghiệp.');

-- BẢNG 4: RESEARCH_PROJECTS
INSERT INTO research_projects (project_id, project_title, research_field, lead_researcher_id, member_list, project_type, status, start_date, end_date, attachment_urls) VALUES
(1, 'Ứng dụng AI trong phân tích dữ liệu cảm biến giao thông', 'Trí tuệ Nhân tạo', 3, 'Nguyễn Văn Anh, Phan Thị Mai', 'Đề tài cấp Trường/Bộ', 'Đang thực hiện', '2024-01-15', '2024-12-30', 'https://drive.google.com/file/d/doc_01'),
(2, 'Nghiên cứu giải pháp Quản lý Khoa học Công nghệ VJU', 'Công nghệ Phần mềm', 4, 'Nguyễn Văn Anh', 'Khóa luận Đại học', 'Cần chỉnh sửa', '2024-02-01', '2024-06-15', 'https://drive.google.com/file/d/doc_02'),
(3, 'Dự đoán chuỗi thời gian bằng Mô hình Deep Learning', 'Khoa học Máy tính', 5, 'Lê Quốc Dũng, Phạm Văn Hùng', 'Luận văn Cao học', 'Đã nộp', '2023-09-01', '2024-05-30', 'https://drive.google.com/file/d/doc_03'),
(4, 'Phát triển hệ thống điểm danh tự động bằng Face Recognition', 'Thị giác Máy tính', 6, 'Hoàng Thị Hoa, Bùi Anh Tuấn', 'NCKH Sinh viên', 'Đã nghiệm thu', '2023-10-01', '2024-04-15', 'https://drive.google.com/file/d/doc_04'),
(5, 'Tối ưu hóa thuật toán phân cụm trong dữ liệu sinh học', 'Khoa học Máy tính', 7, 'Đỗ Mỹ Linh', 'Khóa luận Đại học', 'Đang thực hiện', '2024-01-10', '2024-06-30', 'https://drive.google.com/file/d/doc_05'),
(6, 'Xây dựng chatbot hỗ trợ tư vấn tuyển sinh đại học', 'Xử lý Ngôn ngữ Tự nhiên', 8, 'Vũ Nam Khánh, Trần Thảo Vy', 'NCKH Sinh viên', 'Đã nộp', '2023-11-15', '2024-05-20', 'https://drive.google.com/file/d/doc_06'),
(7, 'Nghiên cứu mô hình bảo mật Zero Trust cho mạng doanh nghiệp', 'An toàn Thông tin', 3, 'Đặng Hải Sơn', 'Luận văn Cao học', 'Đang thực hiện', '2024-02-15', '2025-01-15', 'https://drive.google.com/file/d/doc_07'),
(8, 'Phân tích cảm xúc bài đăng MXH bằng PhoBERT', 'Xử lý Ngôn ngữ Tự nhiên', 4, 'Ngô Thu Trang', 'Khóa luận Đại học', 'Cần chỉnh sửa', '2024-01-05', '2024-06-10', 'https://drive.google.com/file/d/doc_08'),
(9, 'Xây dựng nền tảng IoT giám sát chất lượng không khí', 'Hệ thống Nhúng', 5, 'Võ Thanh Phong, Hà Hải Yến', 'NCKH Sinh viên', 'Đã nghiệm thu', '2023-08-01', '2024-02-28', 'https://drive.google.com/file/d/doc_09'),
(10, 'Hệ thống khuyến nghị học tập dựa trên lịch sử GPA', 'Trí tuệ Nhân tạo', 6, 'Nguyễn Văn Anh', 'Khóa luận Đại học', 'Đang thực hiện', '2024-02-01', '2024-07-01', 'https://drive.google.com/file/d/doc_10'),
(11, 'Nghiên cứu ứng dụng Blockchain trong quản lý văn bằng', 'Công nghệ Phần mềm', 7, 'Phan Thị Mai', 'Đề tài cấp Trường/Bộ', 'Đang thực hiện', '2024-03-01', '2025-03-01', 'https://drive.google.com/file/d/doc_11'),
(12, 'Phát triển ứng dụng Mobile giám sát sức khỏe người già', 'Lập trình Di động', 8, 'Lê Quốc Dũng', 'NCKH Sinh viên', 'Đã nộp', '2023-12-01', '2024-05-15', 'https://drive.google.com/file/d/doc_12'),
(13, 'Đánh giá hiệu năng kiến trúc Serverless trên AWS', 'Điện toán Đám mây', 3, 'Hoàng Thị Hoa', 'Khóa luận Đại học', 'Đã nghiệm thu', '2023-09-15', '2024-01-30', 'https://drive.google.com/file/d/doc_13'),
(14, 'Dự đoán giá chứng khoán bằng LSTM và GRU', 'Khoa học Máy tính', 4, 'Bùi Anh Tuấn', 'Luận văn Cao học', 'Đang thực hiện', '2024-01-01', '2024-11-30', 'https://drive.google.com/file/d/doc_14'),
(15, 'Tự động hóa phát hiện lỗ hổng SQL Injection bằng AI', 'An toàn Thông tin', 5, 'Đỗ Mỹ Linh', 'Khóa luận Đại học', 'Cần chỉnh sửa', '2024-02-10', '2024-06-25', 'https://drive.google.com/file/d/doc_15'),
(16, 'Nghiên cứu giải pháp xe tự hành thu nhỏ dùng ROS', 'Hệ thống Nhúng', 6, 'Vũ Nam Khánh', 'Đề tài cấp Trường/Bộ', 'Đang thực hiện', '2024-01-20', '2024-12-20', 'https://drive.google.com/file/d/doc_16'),
(17, 'Phát hiện mã độc trong tệp Android APK bằng Random Forest', 'An toàn Thông tin', 7, 'Trần Thảo Vy', 'NCKH Sinh viên', 'Đã nộp', '2023-11-01', '2024-04-30', 'https://drive.google.com/file/d/doc_17'),
(18, 'Phân tích dữ liệu lớn hành vi người tiêu dùng E-commerce', 'Khai phá Dữ liệu', 8, 'Đặng Hải Sơn', 'Luận văn Cao học', 'Đã nghiệm thu', '2023-06-01', '2024-02-15', 'https://drive.google.com/file/d/doc_18'),
(19, 'Hệ thống trích xuất thông tin tự động từ hóa đơn PDF', 'Thị giác Máy tính', 3, 'Ngô Thu Trang', 'Khóa luận Đại học', 'Đang thực hiện', '2024-02-05', '2024-06-20', 'https://drive.google.com/file/d/doc_19'),
(20, 'Tối ưu hóa tuyến đường giao hàng trong Smart City', 'Khoa học Máy tính', 4, 'Võ Thanh Phong', 'NCKH Sinh viên', 'Đã nghiệm thu', '2023-10-15', '2024-03-30', 'https://drive.google.com/file/d/doc_20');

-- BẢNG 5: GUIDANCE_ASSIGNMENTS
INSERT INTO guidance_assignments (assignment_id, advisor_id, student_code, project_id, course_code, guidance_type, deadline, progress, score, evaluation_notes) VALUES
(1, 3, '21020001', 2, 'INT3306', 'Hướng dẫn Đại học', '2024-06-15', 85, 9.00, 'Khóa luận hoàn thành tốt phần UI và DB, cần sửa tài liệu theo góp ý.'),
(2, 4, '22020055', 1, 'INT3401', 'Hướng dẫn Đại học', '2024-12-30', 60, 8.50, 'Đang tiến hành thu thập và gán nhãn dữ liệu.'),
(3, 3, '20021102', 3, 'INT7001', 'Hướng dẫn Cao học', '2024-05-30', 95, 9.75, 'Luận văn xuất sắc, chuẩn bị bảo vệ cấp đại học.'),
(4, 5, '21020002', 4, 'INT3704', 'Hướng dẫn Đại học', '2024-04-15', 100, 9.20, 'Thực nghiệm hệ thống chạy ổn định trên Raspberry Pi.'),
(5, 6, '22020056', 5, 'INT3110', 'Hướng dẫn Đại học', '2024-06-30', 70, 7.80, 'Tiến độ đúng hạn nhưng thuật toán tối ưu chưa rõ ràng.'),
(6, 7, '21020003', 6, 'INT3602', 'Hướng dẫn Đại học', '2024-05-20', 90, 8.90, 'Chatbot phản hồi chính xác các câu hỏi mẫu.'),
(7, 8, '20021103', 7, 'INT7002', 'Hướng dẫn Cao học', '2025-01-15', 40, 8.00, 'Mới hoàn thành chương 1 và chương 2 của luận văn.'),
(8, 3, '22020057', 8, 'INT3602', 'Hướng dẫn Đại học', '2024-06-10', 75, 8.25, 'Cần cải thiện thêm độ chính xác của mô hình PhoBERT.'),
(9, 4, '21020004', 9, 'INT3801', 'Hướng dẫn Đại học', '2024-02-28', 100, 9.40, 'Mô hình phần cứng IoT chạy tin cậy trong thực tế.'),
(10, 5, '23020010', 10, 'INT3308', 'Hướng dẫn Đại học', '2024-07-01', 55, 7.50, 'Cần vẽ lại biểu đồ tuần tự UML đúng tiêu chuẩn.'),
(11, 6, '22020058', 11, 'INT3110', 'Hướng dẫn Đại học', '2025-03-01', 30, 8.10, 'Đang nghiên cứu viết Smart Contract trên Ethereum.'),
(12, 7, '21020005', 12, 'INT3209', 'Hướng dẫn Đại học', '2024-05-15', 92, 9.10, 'Giao diện Flutter mượt mà, kết nối API ổn định.'),
(13, 8, '21020006', 13, 'INT3505', 'Hướng dẫn Đại học', '2024-01-30', 100, 8.80, 'Đã hoàn thành cấu hình AWS Lambda và DynamoDB.'),
(14, 3, '22020059', 14, 'INT3405', 'Hướng dẫn Cao học', '2024-11-30', 65, 8.40, 'Mô hình LSTM cho kết quả dự đoán khả quan.'),
(15, 4, '20021104', 15, 'INT3501', 'Hướng dẫn Cao học', '2024-06-25', 80, 8.60, 'Đã phát hiện thành công 90% mẫu SQLi thử nghiệm.'),
(16, 5, '21020007', 16, 'INT3801', 'Hướng dẫn Đại học', '2024-12-20', 50, 7.90, 'Xe tự hành đã chạy thử thành công trong mô hình hẹp.'),
(17, 6, '22020060', 17, 'INT3501', 'Hướng dẫn Đại học', '2024-04-30', 95, 9.30, 'Kết quả trích xuất đặc trưng tệp APK đạt độ tin cậy cao.'),
(18, 7, '21020008', 18, 'INT3412', 'Hướng dẫn Đại học', '2024-02-15', 100, 9.60, 'Báo cáo luận văn được hội đồng đánh giá xuất sắc.'),
(19, 8, '23020011', 19, 'INT3704', 'Hướng dẫn Đại học', '2024-06-20', 70, 8.00, 'Thuật toán OCR nhận diện chữ tiếng Việt tương đối tốt.'),
(20, 3, '20021105', 20, 'INT3309', 'Hướng dẫn Cao học', '2024-03-30', 100, 9.50, 'Thuật toán Di truyền (GA) giúp giảm 20% thời gian di chuyển.');