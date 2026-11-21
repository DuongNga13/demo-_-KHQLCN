package com.example.final_web.Rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.DashboardOverviewDTO;
import com.example.final_web.dto.UpcomingTaskRequestDTO;
import com.example.final_web.dto.UpcomingTaskResponseDTO;
import com.example.final_web.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.DASHBOARD_API)
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<DashboardOverviewDTO>> getDashboardOverview() {
        DashboardOverviewDTO overview = dashboardService.getDashboardOverview();
        return ResponseEntity.ok(ApiResponse.ok(overview));
    }

    @GetMapping("/tasks")
    public ResponseEntity<ApiResponse<PageResponse<UpcomingTaskResponseDTO>>> getUpcomingTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String module,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<UpcomingTaskResponseDTO> response = dashboardService.getUpcomingTasks(keyword, status, module, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/tasks")
    public ResponseEntity<ApiResponse<UpcomingTaskResponseDTO>> createUpcomingTask(
            @Valid @RequestBody UpcomingTaskRequestDTO request) {
        UpcomingTaskResponseDTO response = dashboardService.createUpcomingTask(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<ApiResponse<UpcomingTaskResponseDTO>> updateUpcomingTask(
            @PathVariable Integer id,
            @Valid @RequestBody UpcomingTaskRequestDTO request) {
        UpcomingTaskResponseDTO response = dashboardService.updateUpcomingTask(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUpcomingTask(@PathVariable Integer id) {
        dashboardService.deleteUpcomingTask(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
