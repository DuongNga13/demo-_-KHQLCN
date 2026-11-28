# Dừng toàn bộ các dịch vụ trên cổng 8080 và 8081
$ports = @(8080, 8081)

foreach ($port in $ports) {
    $conns = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if ($conns) {
        foreach ($conn in $conns) {
            $pidToKill = $conn.OwningProcess
            Write-Host "[*] Đang dừng tiến trình PID $pidToKill trên cổng $port..." -ForegroundColor Yellow
            Stop-Process -Id $pidToKill -Force -ErrorAction SilentlyContinue
        }
        Write-Host "[OK] Đã giải phóng cổng $port" -ForegroundColor Green
    } else {
        Write-Host "[-] Cổng $port không có tiến trình nào đang chạy" -ForegroundColor Gray
    }
}
