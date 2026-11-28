package com.example.final_web.dto;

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

    @NotBlank(message = "Tiêu đề thông báo không được để trống")
    @Size(max = 255, message = "Tiêu đề tối đa 255 ký tự")
    private String title;

    @NotBlank(message = "Nội dung thông báo không được để trống")
    private String content;

    @NotBlank(message = "Danh mục thông báo không được để trống")
    @Pattern(
        regexp = "^(NCKH|Báo cáo|Hội thảo|Đào tạo)$",
        message = "Danh mục phải thuộc: NCKH, Báo cáo, Hội thảo, Đào tạo"
    )
    private String category;
}
