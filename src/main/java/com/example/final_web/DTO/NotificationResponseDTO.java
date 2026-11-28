package com.example.final_web.dto;

import com.example.final_web.entity.Notification;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponseDTO {

    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private String category;
    private boolean read;
    private LocalDateTime createdAt;

    public static NotificationResponseDTO fromEntity(Notification entity) {
        if (entity == null) {
            return null;
        }
        return NotificationResponseDTO.builder()
                .id(entity.getNotificationId())
                .userId(entity.getUserId())
                .title(entity.getTitle())
                .content(entity.getContent())
                .category(entity.getCategory())
                .read(Boolean.TRUE.equals(entity.getIsRead()))
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
