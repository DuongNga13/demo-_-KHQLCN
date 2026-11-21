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

    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public String getProjectCode() { return projectCode; }
    public void setProjectCode(String projectCode) { this.projectCode = projectCode; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getResearchField() { return researchField; }
    public void setResearchField(String researchField) { this.researchField = researchField; }

    public Integer getLeadResearcherId() { return leadResearcherId; }
    public void setLeadResearcherId(Integer leadResearcherId) { this.leadResearcherId = leadResearcherId; }

    public String getLeadResearcherName() { return leadResearcherName; }
    public void setLeadResearcherName(String leadResearcherName) { this.leadResearcherName = leadResearcherName; }

    public String getLeadResearcherEmail() { return leadResearcherEmail; }
    public void setLeadResearcherEmail(String leadResearcherEmail) { this.leadResearcherEmail = leadResearcherEmail; }

    public String getMemberList() { return memberList; }
    public void setMemberList(String memberList) { this.memberList = memberList; }

    public String getProjectType() { return projectType; }
    public void setProjectType(String projectType) { this.projectType = projectType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public LocalDate getExpectedReportDate() { return expectedReportDate; }
    public void setExpectedReportDate(LocalDate expectedReportDate) { this.expectedReportDate = expectedReportDate; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRanking() { return ranking; }
    public void setRanking(String ranking) { this.ranking = ranking; }

    public String getHostingUnit() { return hostingUnit; }
    public void setHostingUnit(String hostingUnit) { this.hostingUnit = hostingUnit; }

    public String getProjectProgram() { return projectProgram; }
    public void setProjectProgram(String projectProgram) { this.projectProgram = projectProgram; }

    public String getAwardForm() { return awardForm; }
    public void setAwardForm(String awardForm) { this.awardForm = awardForm; }

    public LocalDate getAcceptanceDate() { return acceptanceDate; }
    public void setAcceptanceDate(LocalDate acceptanceDate) { this.acceptanceDate = acceptanceDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getAttachmentUrls() { return attachmentUrls; }
    public void setAttachmentUrls(String attachmentUrls) { this.attachmentUrls = attachmentUrls; }
}
