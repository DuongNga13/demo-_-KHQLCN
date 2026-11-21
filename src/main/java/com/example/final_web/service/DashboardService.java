package com.example.final_web.service;

import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.DashboardOverviewDTO;
import com.example.final_web.dto.UpcomingTaskRequestDTO;
import com.example.final_web.dto.UpcomingTaskResponseDTO;

public interface DashboardService {
    DashboardOverviewDTO getDashboardOverview();
    PageResponse<UpcomingTaskResponseDTO> getUpcomingTasks(String keyword, String status, String module, int page, int size);
    UpcomingTaskResponseDTO createUpcomingTask(UpcomingTaskRequestDTO request);
    UpcomingTaskResponseDTO updateUpcomingTask(Integer taskId, UpcomingTaskRequestDTO request);
    void deleteUpcomingTask(Integer taskId);
}
