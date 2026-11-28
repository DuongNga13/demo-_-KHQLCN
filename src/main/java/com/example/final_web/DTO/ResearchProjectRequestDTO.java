package com.example.final_web.dto;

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

    @NotBlank(message = "Tên đề tài không được để trống")
    private String projectTitle;

    @NotBlank(message = "Lĩnh vực nghiên cứu không được để trống")
    private String researchField;

    private Integer leadResearcherId;

    private String memberList;

    @NotBlank(message = "Cấp / Loại đề tài không được để trống")
    private String projectType; // NCKH Sinh viên, Khóa luận Đại học, Luận văn Cao học, Đề tài cấp Trường, Đề tài cấp cơ sở

    private String status; // Đang thực hiện, Đã nộp, Đã nghiệm thu, Cần chỉnh sửa, Chờ báo cáo, Đăng ký mới

    @NotNull(message = "Ngày bắt đầu không được để trống")
    private LocalDate startDate;

    @NotNull(message = "Ngày kết thúc không được để trống")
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
