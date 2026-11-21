package com.example.final_web.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import com.example.final_web.dto.InternationalConferenceRequestDTO;
import com.example.final_web.dto.InternationalConferenceResponseDTO;

@Entity
@Table(name = "international_conferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternationalConference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "conference_id")
    private Integer conferenceId;

    @Column(name = "conference_name", nullable = false, length = 255)
    private String conferenceName;

    @Column(name = "submission_deadline")
    private LocalDate submissionDeadline;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "location", length = 150)
    private String location; // Tokyo, Nhật Bản; Seoul, Hàn Quốc

    @Column(name = "field", length = 100)
    private String field; // Môi trường, Khoa học dữ liệu, etc.

    @Column(name = "resolution_status", length = 50)
    private String resolutionStatus; // Chờ giải quyết, Đang giải quyết, Đã giải quyết

    @Column(name = "academic_year", length = 50)
    private String academicYear; // 2025–2026

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // Explicit Getters and Setters
    public Integer getConferenceId() { return conferenceId; }
    public void setConferenceId(Integer conferenceId) { this.conferenceId = conferenceId; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    public String getConferenceName() { return conferenceName; }
    public void setConferenceName(String conferenceName) { this.conferenceName = conferenceName; }

    public LocalDate getSubmissionDeadline() { return submissionDeadline; }
    public void setSubmissionDeadline(LocalDate submissionDeadline) { this.submissionDeadline = submissionDeadline; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }

    public String getResolutionStatus() { return resolutionStatus; }
    public void setResolutionStatus(String resolutionStatus) { this.resolutionStatus = resolutionStatus; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // ==================== MAPPER METHODS ====================
    public static InternationalConference toEntity(InternationalConferenceRequestDTO dto) {
        if (dto == null) return null;
        InternationalConference conf = new InternationalConference();
        conf.setConferenceName(dto.getConferenceName());
        conf.setSubmissionDeadline(dto.getSubmissionDeadline());
        conf.setStartDate(dto.getStartDate());
        conf.setEndDate(dto.getEndDate());
        conf.setLocation(dto.getLocation());
        conf.setField(dto.getField());
        conf.setResolutionStatus(dto.getResolutionStatus() != null ? dto.getResolutionStatus() : "Chờ giải quyết");
        conf.setAcademicYear(dto.getAcademicYear());
        conf.setNotes(dto.getNotes());
        return conf;
    }

    public static InternationalConferenceResponseDTO toDTO(InternationalConference entity) {
        if (entity == null) return null;
        InternationalConferenceResponseDTO dto = new InternationalConferenceResponseDTO();
        dto.setConferenceId(entity.getConferenceId());
        dto.setConferenceName(entity.getConferenceName());
        dto.setSubmissionDeadline(entity.getSubmissionDeadline());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setLocation(entity.getLocation());
        dto.setField(entity.getField());
        dto.setResolutionStatus(entity.getResolutionStatus());
        dto.setAcademicYear(entity.getAcademicYear());
        dto.setNotes(entity.getNotes());
        return dto;
    }

    public static void updateEntity(InternationalConference entity, InternationalConferenceRequestDTO dto) {
        if (entity == null || dto == null) return;
        if (dto.getConferenceName() != null) entity.setConferenceName(dto.getConferenceName());
        if (dto.getSubmissionDeadline() != null) entity.setSubmissionDeadline(dto.getSubmissionDeadline());
        if (dto.getStartDate() != null) entity.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) entity.setEndDate(dto.getEndDate());
        if (dto.getLocation() != null) entity.setLocation(dto.getLocation());
        if (dto.getField() != null) entity.setField(dto.getField());
        if (dto.getResolutionStatus() != null) entity.setResolutionStatus(dto.getResolutionStatus());
        if (dto.getAcademicYear() != null) entity.setAcademicYear(dto.getAcademicYear());
        if (dto.getNotes() != null) entity.setNotes(dto.getNotes());
    }
}
