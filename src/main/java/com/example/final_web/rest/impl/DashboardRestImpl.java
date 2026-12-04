package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.DashboardOverviewDTO;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.UpcomingTaskRequestDTO;
import com.example.final_web.dto.UpcomingTaskResponseDTO;
import com.example.final_web.rest.DashboardRest;
import com.example.final_web.service.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardRestImpl implements DashboardRest {

    private final DashboardService dashboardService;

    public DashboardRestImpl(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Override
    public ResponseEntity<ApiResponse<DashboardOverviewDTO>> getDashboardOverview(Integer userId, String role) {
        DashboardOverviewDTO overview = dashboardService.getDashboardOverview(userId, role);
        return ResponseEntity.ok(ApiResponse.ok(overview));
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<UpcomingTaskResponseDTO>>> getUpcomingTasks(
            Integer userId, String role, String keyword, String status, String module, int page, int size) {
        PageResponse<UpcomingTaskResponseDTO> response = dashboardService.getUpcomingTasks(userId, role, keyword, status, module, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<UpcomingTaskResponseDTO>> createUpcomingTask(UpcomingTaskRequestDTO request) {
        UpcomingTaskResponseDTO response = dashboardService.createUpcomingTask(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<UpcomingTaskResponseDTO>> updateUpcomingTask(Integer id, UpcomingTaskRequestDTO request) {
        UpcomingTaskResponseDTO response = dashboardService.updateUpcomingTask(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteUpcomingTask(Integer id) {
        dashboardService.deleteUpcomingTask(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
