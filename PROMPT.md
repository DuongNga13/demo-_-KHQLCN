# Ralph Loop Autonomous Execution Prompt

Mục tiêu: Đọc `prd.json`, chọn task có trạng thái "PENDING" với độ ưu tiên cao nhất, triển khai mã nguồn Java theo đúng quy chuẩn `springboot-standards`, kiểm tra biên dịch bằng `./mvnw.cmd clean test-compile`, commit vào git, cập nhật `prd.json` và `progress.txt`.
Lặp lại cho đến khi toàn bộ task hoàn thành, sau đó xuất `RALPH_LOOP_COMPLETED`.
