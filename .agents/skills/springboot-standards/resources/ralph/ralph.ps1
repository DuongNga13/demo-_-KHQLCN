# ==============================================================================
# Ralph Loop Autonomous Execution Script for Windows PowerShell
# Usage: .\ralph.ps1 [-MaxIterations 20] [-AgentCli "claude"]
# ==============================================================================
param (
    [int]$MaxIterations = 20,
    [string]$AgentCli = "claude"
)

$ErrorActionPreference = "Continue"

Write-Host "==========================================================" -ForegroundColor Green
Write-Host "   BẮT ĐẦU VÒNG LẶP TỰ HÀNH RALPH LOOP (MAX: $MaxIterations)" -ForegroundColor Green
Write-Host "   Agent CLI: $AgentCli" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green

if (-not (Test-Path "PROMPT.md")) {
    Write-Error "Không tìm thấy file PROMPT.md tại thư mục hiện tại!"
    exit 1
}

if (-not (Test-Path "prd.json")) {
    Write-Error "Không tìm thấy file prd.json tại thư mục hiện tại!"
    exit 1
}

if (-not (Test-Path "progress.txt")) {
    New-Item -Path "progress.txt" -ItemType File -Force | Out-Null
}

$iteration = 1

while ($iteration -le $MaxIterations) {
    Write-Host "`n----------------------------------------------------------" -ForegroundColor Cyan
    Write-Host ">>> [RALPH LOOP] Vòng lặp #$iteration / $MaxIterations đang chạy..." -ForegroundColor Cyan
    Write-Host "----------------------------------------------------------" -ForegroundColor Cyan

    # Đọc nội dung PROMPT.md và cấp cho Agent
    $promptContent = Get-Content -Path "PROMPT.md" -Raw

    try {
        if ($AgentCli -eq "claude") {
            $output = $promptContent | & claude --dangerously-skip-permissions 2>&1 | Out-String
        } elseif ($AgentCli -eq "agy") {
            $output = & agy run $promptContent 2>&1 | Out-String
        } else {
            $output = $promptContent | & $AgentCli 2>&1 | Out-String
        }
    } catch {
        Write-Warning "Lỗi khi gọi CLI $AgentCli: $_"
        $output = $_.ToString()
    }

    Write-Host $output

    # Kiểm tra tín hiệu hoàn thành toàn bộ công việc
    if ($output -match "RALPH_LOOP_COMPLETED") {
        Write-Host "`n==========================================================" -ForegroundColor Green
        Write-Host "   🎉 TẤT CẢ NHIỆM VỤ ĐÃ HOÀN THÀNH TẠI VÒNG LẶP #$iteration!" -ForegroundColor Green
        Write-Host "==========================================================" -ForegroundColor Green
        break
    }

    $iteration++
    Write-Host "`n[Nghỉ 3 giây trước vòng lặp kế tiếp...]" -ForegroundColor DarkGray
    Start-Sleep -Seconds 3
}

if ($iteration -gt $MaxIterations) {
    Write-Warning "`n[CẢNH BÁO] Đã đạt giới hạn tối đa $MaxIterations vòng lặp. Vui lòng kiểm tra lại progress.txt và prd.json!"
}
