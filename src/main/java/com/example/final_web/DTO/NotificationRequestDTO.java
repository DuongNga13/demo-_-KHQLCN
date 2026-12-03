package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationRequestDTO {

    private Integer userId;

    @NotBlank(message = MessageConstants.VAL_NOTIF_TITLE_REQUIRED)
    @Size(max = 255, message = MessageConstants.VAL_NOTIF_TITLE_MAX)
    private String title;

    @NotBlank(message = MessageConstants.VAL_NOTIF_CONTENT_REQUIRED)
    private String content;

    @NotBlank(message = MessageConstants.VAL_NOTIF_CATEGORY_REQUIRED)
    @Pattern(
        regexp = "^(NCKH|Báo cáo|Hội thảo|Đào tạo)$",
        message = MessageConstants.VAL_NOTIF_CATEGORY_INVALID
    )
    private String category;
}
