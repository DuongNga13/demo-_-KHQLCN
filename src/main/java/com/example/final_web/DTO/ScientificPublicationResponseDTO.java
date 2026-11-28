package com.example.final_web.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScientificPublicationResponseDTO {
    private Integer publicationId;
    private String title;
    private Integer authorCount;
    private String journalConferenceType;
    private String journalName;
    private String conferenceName;
    private LocalDate publicationDate;
    private String publicationMonthYear;
    private String semesterYear;
    private String evidenceFileUrl;
    private String internationalStandardCode;
    private String volumeIssue;
    private String articlePages;
    private BigDecimal maxScore;
    private BigDecimal fundingSupport;
    private String academicDiscipline;
    private String linkDoi;
    private String language;
    private Integer projectId;
    private String projectTitle;
    private String researchGroup;
    private Integer citationCount;
    private String authorNames;
    private String journalNumber;
    private String status;
}
