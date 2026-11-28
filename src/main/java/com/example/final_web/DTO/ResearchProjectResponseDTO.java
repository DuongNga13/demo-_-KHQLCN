package com.example.final_web.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResearchProjectResponseDTO {
    private Integer projectId;
    private String projectCode;
    private String projectTitle;
    private String researchField;
    private Integer leadResearcherId;
    private String leadResearcherName;
    private String leadResearcherEmail;
    private String memberList;
    private String projectType;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate expectedReportDate;
    private String language;
    private String description;
    private String ranking;
    private String hostingUnit;
    private String projectProgram;
    private String awardForm;
    private LocalDate acceptanceDate;
    private String notes;
    private String attachmentUrls;
}
