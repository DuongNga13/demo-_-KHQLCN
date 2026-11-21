package com.example.final_web.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import com.example.final_web.dto.ResearchProjectRequestDTO;
import com.example.final_web.dto.ResearchProjectResponseDTO;

@Entity
@Table(name = "research_projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResearchProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id")
    private Integer projectId;

    @Column(name = "project_code", length = 50)
    private String projectCode; // e.g. VJU-MH-2025-01

    @Column(name = "project_title", nullable = false, length = 255)
    private String projectTitle;

    @Column(name = "research_field", nullable = false, length = 100)
    private String researchField;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lead_researcher_id")
    private User leadResearcher;

    @Column(name = "member_list", columnDefinition = "TEXT")
    private String memberList;

    @Column(name = "project_type", nullable = false, length = 100)
    private String projectType; // NCKH Sinh viên, Khóa luận Đại học, Luận văn Cao học, Đề tài cấp Trường, Đề tài cấp Trường/Bộ, Đề tài cấp cơ sở

    @Column(name = "status", nullable = false, length = 100)
    private String status; // Đang thực hiện, Đã nộp, Đã nghiệm thu, Cần chỉnh sửa, Chờ báo cáo, Đăng ký mới

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "expected_report_date")
    private LocalDate expectedReportDate;

    @Column(name = "language", length = 50)
    private String language; // Tiếng Việt, Tiếng Anh, Tiếng Nhật

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "ranking", length = 50)
    private String ranking; // Chưa xếp loại, Xuất sắc, Tốt, Khá

    @Column(name = "hosting_unit", length = 150)
    private String hostingUnit; // Nhóm Kỹ thuật môi trường, Nhóm Khoa học dữ liệu

    @Column(name = "project_program", length = 200)
    private String projectProgram; // Nghiên cứu phát triển bền vững 2025–2026

    @Column(name = "award_form", length = 100)
    private String awardForm;

    @Column(name = "acceptance_date")
    private LocalDate acceptanceDate;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "attachment_urls", columnDefinition = "TEXT")
    private String attachmentUrls;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // Explicit Getters and Setters
    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    public String getProjectCode() { return projectCode; }
    public void setProjectCode(String projectCode) { this.projectCode = projectCode; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getResearchField() { return researchField; }
    public void setResearchField(String researchField) { this.researchField = researchField; }

    public User getLeadResearcher() { return leadResearcher; }
    public void setLeadResearcher(User leadResearcher) { this.leadResearcher = leadResearcher; }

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

    //mapper
    // ==================== MAPPER METHODS ====================
    public static ResearchProject toEntity(ResearchProjectRequestDTO dto, User leadResearcher) {
        if (dto == null) return null;
        ResearchProject project = new ResearchProject();
        project.setProjectCode(dto.getProjectCode());
        project.setProjectTitle(dto.getProjectTitle());
        project.setResearchField(dto.getResearchField());
        project.setLeadResearcher(leadResearcher);
        project.setMemberList(dto.getMemberList());
        project.setProjectType(dto.getProjectType());
        project.setStatus(dto.getStatus() != null ? dto.getStatus() : "Đang thực hiện");
        project.setStartDate(dto.getStartDate());
        project.setEndDate(dto.getEndDate());
        project.setExpectedReportDate(dto.getExpectedReportDate());
        project.setLanguage(dto.getLanguage());
        project.setDescription(dto.getDescription());
        project.setRanking(dto.getRanking() != null ? dto.getRanking() : "Chưa xếp loại");
        project.setHostingUnit(dto.getHostingUnit());
        project.setProjectProgram(dto.getProjectProgram());
        project.setAwardForm(dto.getAwardForm());
        project.setAcceptanceDate(dto.getAcceptanceDate());
        project.setNotes(dto.getNotes());
        project.setAttachmentUrls(dto.getAttachmentUrls());
        return project;
    }

    public static ResearchProjectResponseDTO toDTO(ResearchProject entity) {
        if (entity == null) return null;
        ResearchProjectResponseDTO dto = new ResearchProjectResponseDTO();
        dto.setProjectId(entity.getProjectId());
        dto.setProjectCode(entity.getProjectCode());
        dto.setProjectTitle(entity.getProjectTitle());
        dto.setResearchField(entity.getResearchField());
        if (entity.getLeadResearcher() != null) {
            dto.setLeadResearcherId(entity.getLeadResearcher().getUserId());
            dto.setLeadResearcherName(entity.getLeadResearcher().getFullName());
            dto.setLeadResearcherEmail(entity.getLeadResearcher().getEmail());
        }
        dto.setMemberList(entity.getMemberList());
        dto.setProjectType(entity.getProjectType());
        dto.setStatus(entity.getStatus());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setExpectedReportDate(entity.getExpectedReportDate());
        dto.setLanguage(entity.getLanguage());
        dto.setDescription(entity.getDescription());
        dto.setRanking(entity.getRanking());
        dto.setHostingUnit(entity.getHostingUnit());
        dto.setProjectProgram(entity.getProjectProgram());
        dto.setAwardForm(entity.getAwardForm());
        dto.setAcceptanceDate(entity.getAcceptanceDate());
        dto.setNotes(entity.getNotes());
        dto.setAttachmentUrls(entity.getAttachmentUrls());
        return dto;
    }

    public static void updateEntity(ResearchProject entity, ResearchProjectRequestDTO dto, User leadResearcher) {
        if (entity == null || dto == null) return;
        if (dto.getProjectCode() != null) entity.setProjectCode(dto.getProjectCode());
        if (dto.getProjectTitle() != null) entity.setProjectTitle(dto.getProjectTitle());
        if (dto.getResearchField() != null) entity.setResearchField(dto.getResearchField());
        if (leadResearcher != null) entity.setLeadResearcher(leadResearcher);
        if (dto.getMemberList() != null) entity.setMemberList(dto.getMemberList());
        if (dto.getProjectType() != null) entity.setProjectType(dto.getProjectType());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
        if (dto.getStartDate() != null) entity.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) entity.setEndDate(dto.getEndDate());
        if (dto.getExpectedReportDate() != null) entity.setExpectedReportDate(dto.getExpectedReportDate());
        if (dto.getLanguage() != null) entity.setLanguage(dto.getLanguage());
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
        if (dto.getRanking() != null) entity.setRanking(dto.getRanking());
        if (dto.getHostingUnit() != null) entity.setHostingUnit(dto.getHostingUnit());
        if (dto.getProjectProgram() != null) entity.setProjectProgram(dto.getProjectProgram());
        if (dto.getAwardForm() != null) entity.setAwardForm(dto.getAwardForm());
        if (dto.getAcceptanceDate() != null) entity.setAcceptanceDate(dto.getAcceptanceDate());
        if (dto.getNotes() != null) entity.setNotes(dto.getNotes());
        if (dto.getAttachmentUrls() != null) entity.setAttachmentUrls(dto.getAttachmentUrls());
    }
}
