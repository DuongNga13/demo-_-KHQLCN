#!/usr/bin/env bash
# ==============================================================================
# Ralph Loop Autonomous Execution Script for Linux / macOS / Git Bash
# Usage: ./ralph.sh [max_iterations]
# ==============================================================================

MAX_ITERATIONS=${1:-20}
AGENT_CLI=${AGENT_CLI:-"claude"}
ITERATION=1

echo "=========================================================="
echo "   BẮT ĐẦU VÒNG LẶP TỰ HÀNH RALPH LOOP (MAX: $MAX_ITERATIONS)"
echo "   Agent CLI: $AGENT_CLI"
echo "=========================================================="

if [ ! -f "PROMPT.md" ]; then
    echo "LỖI: Không tìm thấy file PROMPT.md!"
    exit 1
fi

if [ ! -f "prd.json" ]; then
    echo "LỖI: Không tìm thấy file prd.json!"
    exit 1
fi

touch progress.txt

while [ $ITERATION -le $MAX_ITERATIONS ]; do
    echo ""
    echo "----------------------------------------------------------"
    echo ">>> [RALPH LOOP] Vòng lặp #$ITERATION / $MAX_ITERATIONS đang chạy..."
    echo "----------------------------------------------------------"

    OUTPUT=$(cat PROMPT.md | $AGENT_CLI --dangerously-skip-permissions 2>&1)
    echo "$OUTPUT"

    if echo "$OUTPUT" | grep -q "RALPH_LOOP_COMPLETED"; then
        echo ""
        echo "=========================================================="
        echo "   🎉 TẤT CẢ NHIỆM VỤ ĐÃ HOÀN THÀNH TẠI VÒNG LẶP #$ITERATION!"
        echo "=========================================================="
        break
    fi

    ITERATION=$((ITERATION + 1))
    sleep 3
done

if [ $ITERATION -gt $MAX_ITERATIONS ]; then
    echo ""
    echo "[CẢNH BÁO] Đã đạt giới hạn tối đa $MAX_ITERATIONS vòng lặp. Vui lòng kiểm tra lại progress.txt và prd.json!"
fi
