package com.example.final_web.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationPageDTO {
    private PageResponse<NotificationResponseDTO> page;
    private long unreadCount;
}
