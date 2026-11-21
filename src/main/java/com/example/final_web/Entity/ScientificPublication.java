package com.example.final_web.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.example.final_web.dto.ScientificPublicationRequestDTO;
import com.example.final_web.dto.ScientificPublicationResponseDTO;

@Entity
@Table(name = "scientific_publications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScientificPublication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "publication_id")
    private Integer publicationId;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "author_count")
    private Integer authorCount;

    @Column(name = "journal_conference_type", length = 100)
    private String journalConferenceType; // Tạp chí quốc tế, Hội thảo quốc tế, Tạp chí trong nước, Hội thảo trong nước

    @Column(name = "journal_name", length = 200)
    private String journalName;

    @Column(name = "conference_name", length = 200)
    private String conferenceName;

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    @Column(name = "publication_month_year", length = 20)
    private String publicationMonthYear; // e.g. 09/2025

    @Column(name = "semester_year", length = 50)
    private String semesterYear; // e.g. Học kỳ 1 / 2025–2026

    @Column(name = "evidence_file_url", length = 255)
    private String evidenceFileUrl;

    @Column(name = "international_standard_code", length = 50)
    private String internationalStandardCode; // ISSN / ISBN

    @Column(name = "volume_issue", length = 50)
    private String volumeIssue; // e.g. Tập 12 / Số 3

    @Column(name = "article_pages", length = 50)
    private String articlePages; // e.g. 145–158

    @Column(name = "max_score", precision = 4, scale = 2)
    private BigDecimal maxScore;

    @Column(name = "funding_support", precision = 15, scale = 2)
    private BigDecimal fundingSupport; // e.g. 25000000

    @Column(name = "academic_discipline", length = 100)
    private String academicDiscipline; // e.g. Kỹ thuật môi trường

    @Column(name = "link_doi", length = 255)
    private String linkDoi;

    @Column(name = "language", length = 50)
    private String language; // Tiếng Anh, Tiếng Việt

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private ResearchProject researchProject;

    @Column(name = "research_group", length = 150)
    private String researchGroup;

    @Column(name = "citation_count")
    private Integer citationCount;

    @Column(name = "author_names", length = 255)
    private String authorNames;

    @Column(name = "journal_number", length = 50)
    private String journalNumber;

    @Column(name = "status", length = 50)
    private String status; // Đã cập nhật, Cần bổ sung

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // Explicit Getters and Setters
    public Integer getPublicationId() { return publicationId; }
    public void setPublicationId(Integer publicationId) { this.publicationId = publicationId; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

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

    public ResearchProject getResearchProject() { return researchProject; }
    public void setResearchProject(ResearchProject researchProject) { this.researchProject = researchProject; }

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

    // ==================== MAPPER METHODS ====================
    public static ScientificPublication toEntity(ScientificPublicationRequestDTO dto, ResearchProject project) {
        if (dto == null) return null;
        ScientificPublication pub = new ScientificPublication();
        pub.setTitle(dto.getTitle());
        pub.setAuthorCount(dto.getAuthorCount());
        pub.setJournalConferenceType(dto.getJournalConferenceType());
        pub.setJournalName(dto.getJournalName());
        pub.setConferenceName(dto.getConferenceName());
        pub.setPublicationDate(dto.getPublicationDate());
        pub.setPublicationMonthYear(dto.getPublicationMonthYear());
        pub.setSemesterYear(dto.getSemesterYear());
        pub.setEvidenceFileUrl(dto.getEvidenceFileUrl());
        pub.setInternationalStandardCode(dto.getInternationalStandardCode());
        pub.setVolumeIssue(dto.getVolumeIssue());
        pub.setArticlePages(dto.getArticlePages());
        pub.setMaxScore(dto.getMaxScore());
        pub.setFundingSupport(dto.getFundingSupport());
        pub.setAcademicDiscipline(dto.getAcademicDiscipline());
        pub.setLinkDoi(dto.getLinkDoi());
        pub.setLanguage(dto.getLanguage());
        pub.setResearchProject(project);
        pub.setResearchGroup(dto.getResearchGroup());
        pub.setCitationCount(dto.getCitationCount());
        pub.setAuthorNames(dto.getAuthorNames());
        pub.setJournalNumber(dto.getJournalNumber());
        pub.setStatus(dto.getStatus() != null ? dto.getStatus() : "Đã cập nhật");
        return pub;
    }

    public static ScientificPublicationResponseDTO toDTO(ScientificPublication entity) {
        if (entity == null) return null;
        ScientificPublicationResponseDTO dto = new ScientificPublicationResponseDTO();
        dto.setPublicationId(entity.getPublicationId());
        dto.setTitle(entity.getTitle());
        dto.setAuthorCount(entity.getAuthorCount());
        dto.setJournalConferenceType(entity.getJournalConferenceType());
        dto.setJournalName(entity.getJournalName());
        dto.setConferenceName(entity.getConferenceName());
        dto.setPublicationDate(entity.getPublicationDate());
        dto.setPublicationMonthYear(entity.getPublicationMonthYear());
        dto.setSemesterYear(entity.getSemesterYear());
        dto.setEvidenceFileUrl(entity.getEvidenceFileUrl());
        dto.setInternationalStandardCode(entity.getInternationalStandardCode());
        dto.setVolumeIssue(entity.getVolumeIssue());
        dto.setArticlePages(entity.getArticlePages());
        dto.setMaxScore(entity.getMaxScore());
        dto.setFundingSupport(entity.getFundingSupport());
        dto.setAcademicDiscipline(entity.getAcademicDiscipline());
        dto.setLinkDoi(entity.getLinkDoi());
        dto.setLanguage(entity.getLanguage());
        if (entity.getResearchProject() != null) {
            dto.setProjectId(entity.getResearchProject().getProjectId());
            dto.setProjectTitle(entity.getResearchProject().getProjectTitle());
        }
        dto.setResearchGroup(entity.getResearchGroup());
        dto.setCitationCount(entity.getCitationCount());
        dto.setAuthorNames(entity.getAuthorNames());
        dto.setJournalNumber(entity.getJournalNumber());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    public static void updateEntity(ScientificPublication entity, ScientificPublicationRequestDTO dto, ResearchProject project) {
        if (entity == null || dto == null) return;
        if (dto.getTitle() != null) entity.setTitle(dto.getTitle());
        if (dto.getAuthorCount() != null) entity.setAuthorCount(dto.getAuthorCount());
        if (dto.getJournalConferenceType() != null) entity.setJournalConferenceType(dto.getJournalConferenceType());
        if (dto.getJournalName() != null) entity.setJournalName(dto.getJournalName());
        if (dto.getConferenceName() != null) entity.setConferenceName(dto.getConferenceName());
        if (dto.getPublicationDate() != null) entity.setPublicationDate(dto.getPublicationDate());
        if (dto.getPublicationMonthYear() != null) entity.setPublicationMonthYear(dto.getPublicationMonthYear());
        if (dto.getSemesterYear() != null) entity.setSemesterYear(dto.getSemesterYear());
        if (dto.getEvidenceFileUrl() != null) entity.setEvidenceFileUrl(dto.getEvidenceFileUrl());
        if (dto.getInternationalStandardCode() != null) entity.setInternationalStandardCode(dto.getInternationalStandardCode());
        if (dto.getVolumeIssue() != null) entity.setVolumeIssue(dto.getVolumeIssue());
        if (dto.getArticlePages() != null) entity.setArticlePages(dto.getArticlePages());
        if (dto.getMaxScore() != null) entity.setMaxScore(dto.getMaxScore());
        if (dto.getFundingSupport() != null) entity.setFundingSupport(dto.getFundingSupport());
        if (dto.getAcademicDiscipline() != null) entity.setAcademicDiscipline(dto.getAcademicDiscipline());
        if (dto.getLinkDoi() != null) entity.setLinkDoi(dto.getLinkDoi());
        if (dto.getLanguage() != null) entity.setLanguage(dto.getLanguage());
        if (project != null) entity.setResearchProject(project);
        if (dto.getResearchGroup() != null) entity.setResearchGroup(dto.getResearchGroup());
        if (dto.getCitationCount() != null) entity.setCitationCount(dto.getCitationCount());
        if (dto.getAuthorNames() != null) entity.setAuthorNames(dto.getAuthorNames());
        if (dto.getJournalNumber() != null) entity.setJournalNumber(dto.getJournalNumber());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
    }
}
