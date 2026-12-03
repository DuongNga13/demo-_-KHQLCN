package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResearchProjectRequestDTO {

    private String projectCode; // e.g. VJU-MH-2025-01

    @NotBlank(message = MessageConstants.VAL_PROJECT_TITLE_REQUIRED)
    private String projectTitle;

    @NotBlank(message = MessageConstants.VAL_PROJECT_FIELD_REQUIRED)
    private String researchField;

    private Integer leadResearcherId;

    private String memberList;

    @NotBlank(message = MessageConstants.VAL_PROJECT_TYPE_REQUIRED)
    private String projectType; // NCKH Sinh viên, Khóa luận Đại học, Luận văn Cao học, Đề tài cấp Trường, Đề tài cấp cơ sở

    private String status; // Đang thực hiện, Đã nộp, Đã nghiệm thu, Cần chỉnh sửa, Chờ báo cáo, Đăng ký mới

    @NotNull(message = MessageConstants.VAL_START_DATE_REQUIRED)
    private LocalDate startDate;

    @NotNull(message = MessageConstants.VAL_END_DATE_REQUIRED)
    private LocalDate endDate;

    private LocalDate expectedReportDate;

    private String language; // Tiếng Việt, Tiếng Anh

    private String description;

    private String ranking; // Chưa xếp loại, Xuất sắc, Tốt, Khá

    private String hostingUnit; // Nhóm Kỹ thuật môi trường

    private String projectProgram; // Chương trình dự án

    private String awardForm;

    private LocalDate acceptanceDate;

    private String notes;

    private String attachmentUrls;
}
