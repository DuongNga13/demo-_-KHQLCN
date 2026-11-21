package com.example.final_web.Entity;

import jakarta.persistence.*;
import lombok.*;
import com.example.final_web.dto.DoctoralCandidateDTO;

@Entity
@Table(name = "doctoral_candidates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctoralCandidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "candidate_id")
    private Integer candidateId;

    @Column(name = "candidate_name", nullable = false, length = 100)
    private String candidateName;

    @Column(name = "dissertation_title", nullable = false, length = 255)
    private String dissertationTitle;

    @Column(name = "academic_year_cohort", length = 50)
    private String academicYearCohort; // 2023–2026, Khóa 2023

    @Column(name = "degree_level", length = 50)
    private String degreeLevel; // Tiến sĩ

    @Column(name = "research_status", length = 50)
    private String researchStatus; // Đang nghiên cứu, Chờ bảo vệ, Đã bảo vệ

    @Column(name = "department", length = 100)
    private String department; // Nhóm Kỹ thuật môi trường, Kinh tế và Quản trị

    @Column(name = "training_institution", length = 150)
    private String trainingInstitution; // Trường Đại học Việt Nhật

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "primary_advisor_id")
    private User primaryAdvisor;

    @Column(name = "advisor_names", length = 255)
    private String advisorNames; // Phó giáo sư Lê Thu Hà; Tiến sĩ Trần Quốc Huy

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // Explicit Getters and Setters
    public Integer getCandidateId() { return candidateId; }
    public void setCandidateId(Integer candidateId) { this.candidateId = candidateId; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public String getDissertationTitle() { return dissertationTitle; }
    public void setDissertationTitle(String dissertationTitle) { this.dissertationTitle = dissertationTitle; }

    public String getAcademicYearCohort() { return academicYearCohort; }
    public void setAcademicYearCohort(String academicYearCohort) { this.academicYearCohort = academicYearCohort; }

    public String getDegreeLevel() { return degreeLevel; }
    public void setDegreeLevel(String degreeLevel) { this.degreeLevel = degreeLevel; }

    public String getResearchStatus() { return researchStatus; }
    public void setResearchStatus(String researchStatus) { this.researchStatus = researchStatus; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getTrainingInstitution() { return trainingInstitution; }
    public void setTrainingInstitution(String trainingInstitution) { this.trainingInstitution = trainingInstitution; }

    public User getPrimaryAdvisor() { return primaryAdvisor; }
    public void setPrimaryAdvisor(User primaryAdvisor) { this.primaryAdvisor = primaryAdvisor; }

    public String getAdvisorNames() { return advisorNames; }
    public void setAdvisorNames(String advisorNames) { this.advisorNames = advisorNames; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // ==================== MAPPER METHODS ====================
    public static DoctoralCandidate toEntity(DoctoralCandidateDTO dto, User primaryAdvisor) {
        if (dto == null) return null;
        DoctoralCandidate candidate = new DoctoralCandidate();
        candidate.setCandidateName(dto.getCandidateName());
        candidate.setDissertationTitle(dto.getDissertationTitle());
        candidate.setAcademicYearCohort(dto.getAcademicYearCohort());
        candidate.setDegreeLevel(dto.getDegreeLevel() != null ? dto.getDegreeLevel() : "Tiến sĩ");
        candidate.setResearchStatus(dto.getResearchStatus() != null ? dto.getResearchStatus() : "Đang nghiên cứu");
        candidate.setDepartment(dto.getDepartment());
        candidate.setTrainingInstitution(dto.getTrainingInstitution() != null ? dto.getTrainingInstitution() : "Trường Đại học Việt Nhật");
        candidate.setPrimaryAdvisor(primaryAdvisor);
        candidate.setAdvisorNames(dto.getAdvisorNames());
        candidate.setNotes(dto.getNotes());
        return candidate;
    }

    public static DoctoralCandidateDTO toDTO(DoctoralCandidate entity) {
        if (entity == null) return null;
        DoctoralCandidateDTO dto = new DoctoralCandidateDTO();
        dto.setCandidateId(entity.getCandidateId());
        dto.setCandidateName(entity.getCandidateName());
        dto.setDissertationTitle(entity.getDissertationTitle());
        dto.setAcademicYearCohort(entity.getAcademicYearCohort());
        dto.setDegreeLevel(entity.getDegreeLevel());
        dto.setResearchStatus(entity.getResearchStatus());
        dto.setDepartment(entity.getDepartment());
        dto.setTrainingInstitution(entity.getTrainingInstitution());
        if (entity.getPrimaryAdvisor() != null) {
            dto.setPrimaryAdvisorId(entity.getPrimaryAdvisor().getUserId());
            dto.setPrimaryAdvisorName(entity.getPrimaryAdvisor().getFullName());
        }
        dto.setAdvisorNames(entity.getAdvisorNames());
        dto.setNotes(entity.getNotes());
        return dto;
    }

    public static void updateEntity(DoctoralCandidate entity, DoctoralCandidateDTO dto, User primaryAdvisor) {
        if (entity == null || dto == null) return;
        if (dto.getCandidateName() != null) entity.setCandidateName(dto.getCandidateName());
        if (dto.getDissertationTitle() != null) entity.setDissertationTitle(dto.getDissertationTitle());
        if (dto.getAcademicYearCohort() != null) entity.setAcademicYearCohort(dto.getAcademicYearCohort());
        if (dto.getDegreeLevel() != null) entity.setDegreeLevel(dto.getDegreeLevel());
        if (dto.getResearchStatus() != null) entity.setResearchStatus(dto.getResearchStatus());
        if (dto.getDepartment() != null) entity.setDepartment(dto.getDepartment());
        if (dto.getTrainingInstitution() != null) entity.setTrainingInstitution(dto.getTrainingInstitution());
        if (primaryAdvisor != null) entity.setPrimaryAdvisor(primaryAdvisor);
        if (dto.getAdvisorNames() != null) entity.setAdvisorNames(dto.getAdvisorNames());
        if (dto.getNotes() != null) entity.setNotes(dto.getNotes());
    }
}
