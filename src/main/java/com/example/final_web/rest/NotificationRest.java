package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.NotificationPageDTO;
import com.example.final_web.dto.NotificationRequestDTO;
import com.example.final_web.dto.NotificationResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping(APIConstants.NOTIFICATIONS_API)
public interface NotificationRest {

    @GetMapping
    ResponseEntity<ApiResponse<NotificationPageDTO>> getNotifications(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean read,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @PostMapping
    ResponseEntity<ApiResponse<NotificationResponseDTO>> createNotification(
            @Valid @RequestBody NotificationRequestDTO request);

    @PatchMapping("/{id}/read")
    ResponseEntity<ApiResponse<NotificationResponseDTO>> markAsRead(@PathVariable Integer id);

    @PatchMapping("/read-all")
    ResponseEntity<ApiResponse<Integer>> markAllAsRead(@RequestParam(required = false) Integer userId);

    @DeleteMapping("/{id}")
    ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable Integer id);
}
