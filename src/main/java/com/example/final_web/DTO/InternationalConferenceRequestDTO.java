package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternationalConferenceRequestDTO {

    @NotBlank(message = MessageConstants.VAL_CONFERENCE_NAME_REQUIRED)
    private String conferenceName;

    private LocalDate submissionDeadline;

    private LocalDate startDate;

    private LocalDate endDate;

    private String location; // Tokyo, Nhật Bản

    private String field; // Môi trường, Khoa học dữ liệu

    private String resolutionStatus; // Chờ giải quyết, Đang giải quyết, Đã giải quyết

    private String academicYear; // 2025–2026

    private String notes;
}
