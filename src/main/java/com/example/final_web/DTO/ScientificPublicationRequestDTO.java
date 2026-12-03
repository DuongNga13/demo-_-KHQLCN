package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScientificPublicationRequestDTO {

    @NotBlank(message = MessageConstants.VAL_PUB_TITLE_REQUIRED)
    private String title;

    private Integer authorCount;

    private String journalConferenceType; // Tạp chí quốc tế, Hội thảo quốc tế

    private String journalName;

    private String conferenceName;

    private LocalDate publicationDate;

    private String publicationMonthYear; // 09/2025

    private String semesterYear; // Học kỳ 1 / 2025–2026

    private String evidenceFileUrl;

    private String internationalStandardCode; // ISSN / ISBN

    private String volumeIssue; // Tập 12 / Số 3

    private String articlePages; // 145–158

    private BigDecimal maxScore;

    private BigDecimal fundingSupport; // 25.000.000 VNĐ

    private String academicDiscipline; // Kỹ thuật môi trường

    private String linkDoi;

    private String language; // Tiếng Anh, Tiếng Việt

    private Integer projectId;

    private String researchGroup; // Vật liệu & Phát triển bền vững

    private Integer citationCount;

    private String authorNames; // Trần Quốc Huy; Lê Thu Hà

    private String journalNumber;

    private String status; // Đã cập nhật, Cần bổ sung
}
