-- Đồng bộ với cấu hình datasource trong application.properties (database: khqlcn)
-- Lưu ý: Dữ liệu mẫu và tài khoản mặc định được khởi tạo tự động qua DataInitializer.java khi khởi động ứng dụng.

CREATE DATABASE IF NOT EXISTS khqlcn
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE khqlcn;
