package com.example.final_web.dto;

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

    @NotBlank(message = "Tên bài báo / công bố không được để trống")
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

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Integer getAuthorCount() { return authorCount; }
    public void setAuthorCount(Integer authorCount) { this.authorCount = authorCount; }

    public String getJournalConferenceType() { return journalConferenceType; }
    public void setJournalConferenceType(String journalConferenceType) { this.journalConferenceType = journalConferenceType; }

    public String getJournalName() { return journalName; }
    public void setJournalName(String journalName) { this.journalName = journalName; }

    public String getConferenceName() { return conferenceName; }
    public void setConferenceName(String conferenceName) { this.conferenceName = conferenceName; }

    public LocalDate getPublicationDate() { return publicationDate; }
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }

    public String getPublicationMonthYear() { return publicationMonthYear; }
    public void setPublicationMonthYear(String publicationMonthYear) { this.publicationMonthYear = publicationMonthYear; }

    public String getSemesterYear() { return semesterYear; }
    public void setSemesterYear(String semesterYear) { this.semesterYear = semesterYear; }

    public String getEvidenceFileUrl() { return evidenceFileUrl; }
    public void setEvidenceFileUrl(String evidenceFileUrl) { this.evidenceFileUrl = evidenceFileUrl; }

    public String getInternationalStandardCode() { return internationalStandardCode; }
    public void setInternationalStandardCode(String internationalStandardCode) { this.internationalStandardCode = internationalStandardCode; }

    public String getVolumeIssue() { return volumeIssue; }
    public void setVolumeIssue(String volumeIssue) { this.volumeIssue = volumeIssue; }

    public String getArticlePages() { return articlePages; }
    public void setArticlePages(String articlePages) { this.articlePages = articlePages; }

    public BigDecimal getMaxScore() { return maxScore; }
    public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }

    public BigDecimal getFundingSupport() { return fundingSupport; }
    public void setFundingSupport(BigDecimal fundingSupport) { this.fundingSupport = fundingSupport; }

    public String getAcademicDiscipline() { return academicDiscipline; }
    public void setAcademicDiscipline(String academicDiscipline) { this.academicDiscipline = academicDiscipline; }

    public String getLinkDoi() { return linkDoi; }
    public void setLinkDoi(String linkDoi) { this.linkDoi = linkDoi; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public String getResearchGroup() { return researchGroup; }
    public void setResearchGroup(String researchGroup) { this.researchGroup = researchGroup; }

    public Integer getCitationCount() { return citationCount; }
    public void setCitationCount(Integer citationCount) { this.citationCount = citationCount; }

    public String getAuthorNames() { return authorNames; }
    public void setAuthorNames(String authorNames) { this.authorNames = authorNames; }

    public String getJournalNumber() { return journalNumber; }
    public void setJournalNumber(String journalNumber) { this.journalNumber = journalNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
