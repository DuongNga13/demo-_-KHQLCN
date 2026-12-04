package com.example.final_web.service;

import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.DashboardOverviewDTO;
import com.example.final_web.dto.UpcomingTaskRequestDTO;
import com.example.final_web.dto.UpcomingTaskResponseDTO;

public interface DashboardService {
    DashboardOverviewDTO getDashboardOverview(Integer userId, String role);
    PageResponse<UpcomingTaskResponseDTO> getUpcomingTasks(Integer userId, String role, String keyword, String status, String module, int page, int size);
    UpcomingTaskResponseDTO createUpcomingTask(UpcomingTaskRequestDTO request);
    UpcomingTaskResponseDTO updateUpcomingTask(Integer taskId, UpcomingTaskRequestDTO request);
    void deleteUpcomingTask(Integer taskId);
}
