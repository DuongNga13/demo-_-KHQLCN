@echo off
chcp 65001 >nul
echo =====================================================================
echo    DỪNG TOÀN BỘ HỆ THỐNG (BACKEND & FRONTEND)
echo =====================================================================
echo.

echo Đang giải phóng cổng 8080 (Spring Boot)...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8080" ^| findstr "LISTENING"') do (
    echo [*] Dừng tiến trình PID %%a...
    taskkill /F /PID %%a >nul 2>&1
)

echo Đang giải phóng cổng 8081 (Frontend Vite)...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8081" ^| findstr "LISTENING"') do (
    echo [*] Dừng tiến trình PID %%a...
    taskkill /F /PID %%a >nul 2>&1
)

echo.
echo [OK] Đã tắt sạch các dịch vụ đang chạy trên cổng 8080 và 8081.
pause
