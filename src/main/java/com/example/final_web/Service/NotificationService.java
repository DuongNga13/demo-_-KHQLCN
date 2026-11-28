package com.example.final_web.service;

import com.example.final_web.dto.NotificationPageDTO;
import com.example.final_web.dto.NotificationRequestDTO;
import com.example.final_web.dto.NotificationResponseDTO;

public interface NotificationService {
    NotificationPageDTO getNotifications(Integer userId, String category, Boolean isRead, int page, int size);
    NotificationResponseDTO createNotification(NotificationRequestDTO request);
    NotificationResponseDTO markAsRead(Integer id);
    int markAllAsRead(Integer userId);
    void deleteNotification(Integer id);
}
