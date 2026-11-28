# Khởi động toàn bộ hệ sinh thái (MySQL, Spring Boot Backend 8080, Vite Frontend 8081)
$OutputEncoding = [Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "=====================================================================" -ForegroundColor Cyan
Write-Host "   KHỞI ĐỘNG HỆ THỐNG QUẢN LÝ KHOA HỌC & CÔNG NGHỆ (VJU)" -ForegroundColor Cyan
Write-Host "=====================================================================" -ForegroundColor Cyan

# 1. Kiểm tra MySQL
$mysqlService = Get-Service -Name "MySQL84" -ErrorAction SilentlyContinue
if ($mysqlService -and $mysqlService.Status -ne "Running") {
    Write-Host "[*] Đang khởi động MySQL84 service..." -ForegroundColor Yellow
    Start-Service -Name "MySQL84"
}
Write-Host "[OK] MySQL84 đang chạy trên cổng 3306" -ForegroundColor Green

# 2. Cấu hình môi trường
$env:JAVA_HOME = "D:\Program Files Download\Java"
$env:PATH = "C:\Users\admin\AppData\Local\node-v22.14.0-win-x64;$env:JAVA_HOME\bin;$env:PATH"
$env:NODE_OPTIONS = "--experimental-strip-types"

# 3. Chạy Backend
Write-Host "[*] Khởi động Spring Boot Backend (Port 8080)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'D:\Final_Web'; `$env:JAVA_HOME='D:\Program Files Download\Java'; .\mvnw.cmd spring-boot:run"

# 4. Chạy Frontend
Write-Host "[*] Khởi động Vite Frontend (Port 8081)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'D:\Final_Web\Web_QLKHCN\figma-design-code-4da'; `$env:PATH='C:\Users\admin\AppData\Local\node-v22.14.0-win-x64;' + `$env:PATH; `$env:NODE_OPTIONS='--experimental-strip-types'; pnpm dev --port 8081"

Write-Host "`n[OK] Hệ thống đã sẵn sàng!" -ForegroundColor Green
Write-Host "  - Frontend: http://localhost:8081" -ForegroundColor Cyan
Write-Host "  - Backend:  http://localhost:8080" -ForegroundColor Cyan
Write-Host "`nĐang mở trình duyệt..."
Start-Sleep -Seconds 4
Start-Process "http://localhost:8081"
