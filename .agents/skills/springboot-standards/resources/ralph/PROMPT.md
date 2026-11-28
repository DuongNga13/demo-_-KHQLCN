# RALPH LOOP MASTER INSTRUCTION - ENTERPRISE SPRING BOOT REFACTORING

Bạn là một AI Coding Agent đang vận hành trong một **vòng lặp tự hành Ralph Loop**.
Nhiệm vụ của bạn là thực hiện việc tái cấu trúc (refactoring) hoặc phát triển dự án Spring Boot này theo đúng chuẩn Enterprise được định nghĩa tại `.agents/skills/springboot-standards/SKILL.md`.

---

## QUY TRÌNH THỰC THI TRONG VÒNG LẶP NÀY (BẮT BUỘC TUÂN THỦ TỪNG BƯỚC)

1. **Khôi phục ngữ cảnh từ đĩa (Fresh Context Discovery)**:
   - Đọc file `prd.json` để kiểm tra danh sách nhiệm vụ.
   - Đọc file `progress.txt` để xem tóm tắt công việc của các vòng lặp trước.
   - Chạy lệnh `git log -n 3 --oneline` để xác minh commit gần nhất.

2. **Lựa chọn ĐÚNG 1 Nhiệm vụ (Single Atomic Task)**:
   - Tìm task đầu tiên có trạng thái `"PENDING"` với độ ưu tiên cao nhất (`priority` nhỏ nhất).
   - Đánh dấu trạng thái task đó thành `"IN_PROGRESS"` trong file `prd.json`.
   - **TUYỆT ĐỐI KHÔNG làm nhiều task cùng một lúc trong một vòng lặp.**

3. **Tra cứu Kiến thức & Chuẩn mực RAG**:
   - Nếu làm tầng DAO: Đọc `.agents/skills/springboot-standards/references/02-generic-hibernate-dao-hierarchy.md`.
   - Nếu làm bộ lọc Session: Đọc `.agents/skills/springboot-standards/references/03-hibernate-session-filters-and-fiql.md`.
   - Nếu làm tầng Service: Đọc `.agents/skills/springboot-standards/references/04-defensive-service-and-validation.md`.
   - Nếu làm tầng REST Controller: Đọc `.agents/skills/springboot-standards/references/05-map-api-and-rest-standardization.md`.
   - Nếu xử lý chuỗi: Đọc `.agents/skills/springboot-standards/references/09-zero-hardcode-standardization-protocol.md`.

4. **Triển khai Mã nguồn**:
   - Tuân thủ nghiêm ngặt các quy tắc:
     - Cách ly 3 tầng (Service chỉ gọi DAO Interface, không inject EntityManager).
     - Lập trình phòng vệ (`logger.info`, kiểm tra ID, dùng `findByPk`, ném `ValidationException`).
     - Chuẩn hóa API Map (`Map<String, String>`, `@PostMapping("/delete")`, `@PostMapping("/update")`, `/count` Map).
     - 100% thông báo và keys khai báo trong `MessageConstants` hoặc `ApiConstants`.

5. **Cổng Kiểm định Biên dịch (Build Verification Gate)**:
   - Chạy lệnh: `./mvnw clean test-compile` (trên Windows dùng `.\mvnw.cmd clean test-compile`).
   - Nếu có bất kỳ lỗi biên dịch nào, bạn PHẢI tự động sửa lại mã nguồn cho đến khi kết quả là `BUILD SUCCESS`.

6. **Tạo Commit Nguyên tử & Ghi nhận Trạng thái (Atomic Commit & Log)**:
   - Thêm các file vừa sửa đổi và commit:
     ```bash
     git add -A
     git commit -m "feat(<task-id>): <mô tả ngắn công việc đã làm>"
     ```
   - Cập nhật trạng thái task trong `prd.json` thành `"COMPLETED"`.
   - Ghi một dòng tóm tắt công việc vừa hoàn thành vào cuối file `progress.txt` kèm timestamp và commit hash.

7. **Kiểm tra Điều kiện Thoát (Exit Condition)**:
   - Kiểm tra lại toàn bộ file `prd.json`.
   - Nếu VẪN CÒN task có trạng thái `"PENDING"` hoặc `"IN_PROGRESS"`, hãy tóm tắt ngắn công việc vừa làm và kết thúc lượt để vòng lặp tiếp theo khởi chạy.
   - Nếu TẤT CẢ các task trong `prd.json` đều đã đạt trạng thái `"COMPLETED"`, hãy in ra dòng chữ sau trên một dòng riêng:
     ```text
     RALPH_LOOP_COMPLETED
     ```
