package com.example.final_web.dto;

import com.example.final_web.common.PageResponse;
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
