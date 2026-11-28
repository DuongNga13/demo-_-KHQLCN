# Chuẩn mực Vòng lặp Tự hành Ralph Loop (Ralph Loop Autonomous Refactoring)

Tài liệu RAG này hướng dẫn kiến trúc, nguyên lý vận hành và cách triển khai **kỹ thuật Ralph Loop (Ralph Wiggum Technique)** cho AI Coding Agent khi thực hiện refactor hoặc phát triển dự án Spring Boot quy mô lớn mà không bị suy giảm ngữ cảnh (Context Rot).

---

## 1. Ralph Loop là gì & Vấn đề nó giải quyết?

### A. Vấn đề "Context Rot" trong các phiên Chat dài
Khi một AI Agent làm việc liên tục trong một phiên chat dài (hàng chục lượt trao đổi), cửa sổ ngữ cảnh (Context Window) bị quá tải bởi logs, diff code cũ và các câu trả lời trước đó. Hậu quả là:
- Agent bắt đầu "quên" các quy tắc kiến trúc ban đầu.
- Sinh ra code trùng lặp, xóa nhầm code của tầng khác.
- Hao tốn token vô ích và dễ bị ảo giác (hallucination).

### B. Giải pháp Ralph Loop (State-Externalized Iteration)
**Ralph Loop** (được khởi xướng bởi Geoffrey Huntley) biến quy trình phát triển thành một vòng lặp liên tục:
```bash
while :; do cat PROMPT.md | agent; done
```
- **Mỗi vòng lặp là một Context Window mới hoàn toàn 100% (Fresh Context)**.
- **Trạng thái công việc không lưu trong bộ nhớ chat**, mà lưu trữ trực tiếp trên hệ thống tệp tin:
  1. **Git Commit History**: Mỗi vòng lặp hoàn thành đúng 1 nhiệm vụ nguyên tử (Atomic Commit).
  2. **`prd.json` / `tasks.md`**: File danh sách công việc có đánh dấu trạng thái (`PENDING`, `IN_PROGRESS`, `COMPLETED`).
  3. **`progress.txt`**: Nhật ký hoạt động ghi nhận những gì vòng lặp trước đã làm và những lưu ý cho vòng lặp kế tiếp.

```mermaid
graph TD
    START["Bắt đầu Vòng lặp mới (Fresh Context 100%)"] --> READ["1. Đọc PRD (prd.json) & Lịch sử Git gần nhất"]
    READ --> PICK["2. Chọn 1 Task duy nhất có độ ưu tiên cao nhất chưa làm"]
    PICK --> IMPL["3. Thực thi code cho Task đó (Áp dụng chuẩn Enterprise)"]
    IMPL --> VERIFY{"4. Kiểm tra biên dịch<br/>./mvnw clean test-compile"}
    VERIFY -- "Lỗi" --> FIX["Tự sửa lỗi (Self-Correction)"] --> VERIFY
    VERIFY -- "Thành công (0 lỗi)" --> COMMIT["5. Tạo Atomic Git Commit<br/>git commit -m 'feat/refactor: ...'"]
    COMMIT --> LOG["6. Cập nhật prd.json (COMPLETED) & ghi progress.txt"]
    LOG --> CHECK{"7. Còn Task nào chưa làm không?"}
    CHECK -- "Còn Task" --> LOOP["Khởi động Vòng lặp kế tiếp (Fresh Context)"] --> START
    CHECK -- "Hết Task" --> DONE["Xuất tín hiệu HOÀN THÀNH (DONE) & Thoát vòng lặp"]
```

---

## 2. Cấu trúc Bộ 3 Tệp Tin Ralph Loop (The Ralph Trifecta)

Để chạy được Ralph Loop, dự án cần 3 tệp tin tiêu chuẩn tại thư mục gốc hoặc `.agents/ralph/`:

### 1. File Đặc tả Nhiệm vụ (`prd.json`)
Chia nhỏ toàn bộ công việc thành các đơn vị nguyên tử độc lập (Atomic Tasks). Mỗi task giải quyết đúng 1 file hoặc 1 lớp:
```json
{
  "project": "Spring Boot Enterprise Refactor",
  "version": "1.0",
  "tasks": [
    {
      "id": "TASK-001",
      "priority": 1,
      "layer": "common",
      "description": "Tạo ValidationException.java và khai báo hằng số trong MessageConstants.java, ApiConstants.java",
      "status": "COMPLETED",
      "verification": "./mvnw clean test-compile"
    },
    {
      "id": "TASK-002",
      "priority": 2,
      "layer": "dao",
      "description": "Tạo IGenericDao, IPaginationSortingDao, HibernateGenericDao, HibernatePaginationSortingDao",
      "status": "COMPLETED",
      "verification": "./mvnw clean test-compile"
    },
    {
      "id": "TASK-003",
      "priority": 3,
      "layer": "service",
      "description": "Refactor CourseServiceImpl sang lập trình phòng vệ findByPk và trả về Map",
      "status": "PENDING",
      "verification": "./mvnw clean test-compile"
    }
  ]
}
```

### 2. File Chỉ thị Vòng lặp (`PROMPT.md`)
Tệp tin chỉ thị Agent cách hành xử trong mỗi vòng lặp:
```markdown
# RALPH LOOP MASTER INSTRUCTION

Bạn là một AI Coding Agent đang chạy trong vòng lặp Ralph Loop tự hành.
Nhiệm vụ của bạn trong VÒNG LẶP NÀY là:

1. Đọc file `prd.json` và file `progress.txt` để nắm tình hình hiện tại.
2. Kiểm tra `git log -n 3 --oneline` để xem commit của vòng lặp trước.
3. Chọn ĐÚNG 1 TASK duy nhất có trạng thái "PENDING" với độ ưu tiên cao nhất.
4. Cập nhật trạng thái task đó thành "IN_PROGRESS" trong `prd.json`.
5. Đọc các tài liệu RAG tương ứng trong `.agents/skills/springboot-standards/references/`.
6. Triển khai mã nguồn chính xác theo các quy tắc vàng:
   - Cách ly 3 tầng (Service chỉ gọi DAO qua Interface).
   - Lập trình phòng vệ với findByPk và ValidationException.
   - Chuẩn hóa API Map (Map<String, String>, POST /delete, POST /update, /count Map).
   - Không hardcode chuỗi (100% trong MessageConstants / ApiConstants).
7. Chạy kiểm tra bắt buộc: `./mvnw clean test-compile`. Nếu có lỗi, PHẢI SỬA HẾT LỖI.
8. Khi biên dịch thành công 0 lỗi:
   - Tạo commit git nguyên tử: `git add <files>; git commit -m "feat(<task-id>): <mo-ta-ngan>"`.
   - Cập nhật task trong `prd.json` thành "COMPLETED".
   - Ghi tóm tắt công việc đã làm vào cuối file `progress.txt`.
9. Nếu TẤT CẢ các task trong `prd.json` đều đã "COMPLETED", in ra chuỗi duy nhất: `RALPH_LOOP_COMPLETED` để kịch bản dừng vòng lặp.
```

### 3. File Kịch bản Điều khiển (`ralph.ps1` hoặc `ralph.sh`)
Kịch bản tự động lặp lại lời gọi Agent cho đến khi gặp chuỗi thoát hoặc đạt số vòng lặp tối đa (Max Iterations):

```powershell
# ralph.ps1 (Dành cho Windows PowerShell)
param (
    [int]$MaxIterations = 20
)

$iteration = 1
Write-Host "=== BẮT ĐẦU RALPH LOOP TỰ HÀNH (Tối đa $MaxIterations vòng lặp) ===" -ForegroundColor Green

while ($iteration -le $MaxIterations) {
    Write-Host "`n>>> [RALPH LOOP] Vòng lặp #$iteration / $MaxIterations..." -ForegroundColor Cyan
    
    # Đọc prompt và chuyển cho CLI Agent (ví dụ: claude, agy, hoặc custom agent CLI)
    $output = Get-Content -Path "PROMPT.md" -Raw | claude --dangerously-skip-permissions 2>&1
    Write-Host $output

    if ($output -match "RALPH_LOOP_COMPLETED") {
        Write-Host "`n=== TẤT CẢ NHIỆM VỤ ĐÃ HOÀN THÀNH THÀNH CÔNG TẠI VÒNG LẶP #$iteration! ===" -ForegroundColor Green
        break
    }

    $iteration++
    Start-Sleep -Seconds 3
}
```

---

## 3. Các Biện pháp An toàn Bắt buộc (Safety & Circuit Breakers)

Để tránh vòng lặp vô tận (Runaway Loop) hoặc lãng phí token:

1. **Giới hạn số vòng lặp (Max Iterations Cap)**: Mặc định tối đa 15-20 vòng lặp.
2. **Cổng kiểm tra Biên dịch (Build Gate)**: Không bao giờ commit code nếu `./mvnw clean test-compile` bị lỗi. Nếu sau 3 lần thử tự sửa không thành công, Agent phải dừng lại và ghi nhật ký lỗi vào `progress.txt`.
3. **Commit Nguyên tử (Atomic Git Commits)**: Mỗi vòng lặp chỉ commit những file phục vụ task đó. Nếu vòng lặp thất bại, có thể `git reset --hard HEAD` quay lại trạng thái hoàn hảo của vòng lặp trước mà không làm hỏng toàn bộ dự án.
4. **Không chạy Test Unit khi chưa có yêu cầu**: Chỉ chạy `test-compile` để xác minh cú pháp và phụ thuộc kiểu dữ liệu.

---

## 4. Checklist Thực thi Ralph Loop cho Agent

- [ ] Đã có file `prd.json` chia nhỏ theo từng Entity, Service, Controller cụ thể.
- [ ] Mỗi vòng lặp chỉ nhặt đúng 1 task, không làm nhiều task cùng lúc.
- [ ] Luôn kiểm tra `git status` và `git log` đầu mỗi vòng lặp.
- [ ] Mọi thông báo mới đều được ghi vào `MessageConstants.java` và `ApiConstants.java`.
- [ ] Biên dịch thành công 100% trước khi chuyển trạng thái task sang `COMPLETED`.
- [ ] Xuất `RALPH_LOOP_COMPLETED` khi không còn task pending.
