@echo off
chcp 65001 >nul
echo =====================================================================
echo    KHỞI ĐỘNG HỆ THỐNG QUẢN LÝ KHOA HỌC & CÔNG NGHỆ (VJU)
echo =====================================================================
echo.

:: 1. Kiểm tra dịch vụ MySQL
echo [1/3] Kiểm tra cơ sở dữ liệu MySQL...
sc query MySQL84 | findstr /I "RUNNING" >nul
if %ERRORLEVEL% NEQ 0 (
    echo [*] MySQL84 chưa chạy, đang khởi động...
    net start MySQL84
) else (
    echo [OK] Dịch vụ MySQL84 đang hoạt động (Port 3306).
)

:: 2. Thiết lập môi trường
set "JAVA_HOME=D:\Program Files Download\Java"
set "PATH=C:\Users\admin\AppData\Local\node-v22.14.0-win-x64;%JAVA_HOME%\bin;%PATH%"
set "NODE_OPTIONS=--experimental-strip-types"

:: 3. Khởi động Backend Spring Boot trên port 8080
echo.
echo [2/3] Đang khởi động Spring Boot Backend trên cổng 8080...
start "Backend - Spring Boot (Port 8080)" cmd /k "cd /d D:\Final_Web && set "JAVA_HOME=D:\Program Files Download\Java" && .\mvnw.cmd spring-boot:run"

:: 4. Khởi động Frontend Vite trên port 8081
echo.
echo [3/3] Đang khởi động Frontend (Vite) trên cổng 8081...
start "Frontend - Vite React (Port 8081)" cmd /k "cd /d D:\Final_Web\Web_QLKHCN\figma-design-code-4da && set "PATH=C:\Users\admin\AppData\Local\node-v22.14.0-win-x64;%PATH%" && set "NODE_OPTIONS=--experimental-strip-types" && pnpm dev --port 8081"

echo.
echo =====================================================================
echo    HỆ THỐNG ĐANG ĐƯỢC KHỞI CHẠY HOÀN TẤT!
echo    - Backend API: http://localhost:8080/api/v1
echo    - Frontend UI: http://localhost:8081
echo.
echo    Tài khoản demo:
echo    - Quản trị viên: admin / password123
echo    - Sinh viên:     student / password123
echo    - Giảng viên:    teacher / password123
echo =====================================================================

timeout /t 5 >nul
start http://localhost:8081
