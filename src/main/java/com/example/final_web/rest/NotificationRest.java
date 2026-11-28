package com.example.final_web.rest;

import com.example.final_web.dto.NotificationPageDTO;
import com.example.final_web.dto.NotificationRequestDTO;
import com.example.final_web.dto.NotificationResponseDTO;
import com.example.final_web.service.NotificationService;
import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.NOTIFICATIONS_API)
public class NotificationRest {

    private final NotificationService notificationService;

    public NotificationRest(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<NotificationPageDTO>> getNotifications(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean read,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        NotificationPageDTO response = notificationService.getNotifications(userId, category, read, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<NotificationResponseDTO>> createNotification(
            @Valid @RequestBody NotificationRequestDTO request) {
        NotificationResponseDTO response = notificationService.createNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationResponseDTO>> markAsRead(@PathVariable Integer id) {
        NotificationResponseDTO response = notificationService.markAsRead(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Integer>> markAllAsRead(@RequestParam(required = false) Integer userId) {
        int updated = notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_NOTIF_READ_ALL, updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable Integer id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
