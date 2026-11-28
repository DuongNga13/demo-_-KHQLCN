---
trigger: always_on
description: "Quy tắc vận hành vòng lặp tự hành Ralph Loop (Ralph Wiggum Technique) khi phát triển hoặc tái cấu trúc dự án quy mô lớn"
---

# Ralph Loop Autonomous Execution Rules

Khi người dùng yêu cầu thực hiện công việc theo **Ralph Loop** (hoặc khi thực hiện các tác vụ refactor/xây dựng tính năng lớn qua đêm / không có sự giám sát liên tục), Agent **BẮT BUỘC** tuân thủ các quy tắc sau:

---

## 1. Nguyên tắc Cốt lõi của Ralph Loop

1. **State-on-Disk, Fresh Context**:
   - Trạng thái tiến độ công việc **bắt buộc lưu trữ trên đĩa** (`prd.json`, `progress.txt`, và `git log`), KHÔNG phụ thuộc vào bộ nhớ phiên chat dài để chống Context Rot.
2. **Single Atomic Task per Turn**:
   - Trong mỗi vòng lặp, Agent **chỉ được chọn và giải quyết đúng 1 Task duy nhất** có trạng thái `"PENDING"` với độ ưu tiên cao nhất trong `prd.json`.
   - Tuyệt đối không làm nhiều task cùng lúc dẫn đến phình to ngữ cảnh và khó khôi phục khi gặp lỗi.
3. **Mandatory Build Gate**:
   - Trước khi kết thúc bất kỳ vòng lặp nào, bắt buộc phải chạy lệnh kiểm tra biên dịch:
     ```powershell
     .\mvnw.cmd clean test-compile
     ```
   - Nếu có lỗi biên dịch, Agent **phải tự động sửa lỗi ngay lập tức** (tối đa 3 lần thử). Tuyệt đối cấm commit mã nguồn bị lỗi biên dịch vào Git.
4. **Atomic Git Commit per Task**:
   - Mỗi task hoàn thành phải đi kèm đúng 1 commit Git rõ ràng:
     ```bash
     git add -A
     git commit -m "feat(<task-id>): <mô tả ngắn công việc đã làm>"
     ```
   - Cập nhật trạng thái task trong `prd.json` thành `"COMPLETED"` và ghi nhận một dòng log vào `progress.txt`.
5. **Exit Signal (Điều kiện Thoát Vòng lặp)**:
   - Khi tất cả các task trong `prd.json` đều đã đạt trạng thái `"COMPLETED"`, Agent **bắt buộc phải in ra dòng tín hiệu duy nhất**:
     ```text
     RALPH_LOOP_COMPLETED
     ```
   - Tín hiệu này báo cho kịch bản chạy vòng lặp (`ralph.ps1` hoặc `ralph.sh`) tự động dừng an toàn.

---

## 2. Quy trình Kích hoạt Ralph Loop khi cần

- **Cách 1 (Tự động hóa qua Script)**:
  1. Chỉnh sửa danh sách task trong `prd.json`.
  2. Mở terminal và chạy:
     ```powershell
     # Windows:
     .\.agents\skills\springboot-standards\resources\ralph\ralph.ps1 -MaxIterations 20
     ```
- **Cách 2 (Trong phiên Chat với Agent)**:
  - Người dùng có thể yêu cầu: *"Hãy chạy chế độ Ralph Loop để giải quyết lần lượt các task trong `prd.json`."*
  - Agent sẽ đọc `prd.json`, giải quyết từng task một cách có kỷ luật, tự biên dịch, tự commit và cập nhật tiến độ.
