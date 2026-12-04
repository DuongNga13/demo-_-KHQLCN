package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.DashboardOverviewDTO;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.UpcomingTaskRequestDTO;
import com.example.final_web.dto.UpcomingTaskResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping(APIConstants.DASHBOARD_API)
public interface DashboardRest {

    @GetMapping("/overview")
    ResponseEntity<ApiResponse<DashboardOverviewDTO>> getDashboardOverview(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String role);

    @GetMapping("/tasks")
    ResponseEntity<ApiResponse<PageResponse<UpcomingTaskResponseDTO>>> getUpcomingTasks(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String module,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @PostMapping("/tasks")
    ResponseEntity<ApiResponse<UpcomingTaskResponseDTO>> createUpcomingTask(
            @Valid @RequestBody UpcomingTaskRequestDTO request);

    @PutMapping("/tasks/{id}")
    ResponseEntity<ApiResponse<UpcomingTaskResponseDTO>> updateUpcomingTask(
            @PathVariable Integer id,
            @Valid @RequestBody UpcomingTaskRequestDTO request);

    @DeleteMapping("/tasks/{id}")
    ResponseEntity<ApiResponse<Void>> deleteUpcomingTask(@PathVariable Integer id);
}
