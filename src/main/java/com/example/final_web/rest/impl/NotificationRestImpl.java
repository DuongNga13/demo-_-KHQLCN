package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.NotificationPageDTO;
import com.example.final_web.dto.NotificationRequestDTO;
import com.example.final_web.dto.NotificationResponseDTO;
import com.example.final_web.rest.NotificationRest;
import com.example.final_web.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationRestImpl implements NotificationRest {

    private final NotificationService notificationService;

    public NotificationRestImpl(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public ResponseEntity<ApiResponse<NotificationPageDTO>> getNotifications(
            Integer userId, String category, Boolean read, int page, int size) {
        NotificationPageDTO response = notificationService.getNotifications(userId, category, read, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<NotificationResponseDTO>> createNotification(NotificationRequestDTO request) {
        NotificationResponseDTO response = notificationService.createNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<NotificationResponseDTO>> markAsRead(Integer id) {
        NotificationResponseDTO response = notificationService.markAsRead(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Integer>> markAllAsRead(Integer userId) {
        int updated = notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_NOTIF_READ_ALL, updated));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteNotification(Integer id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
