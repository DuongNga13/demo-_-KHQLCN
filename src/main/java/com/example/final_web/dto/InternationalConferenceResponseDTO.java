package com.example.final_web.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternationalConferenceResponseDTO {
    private Integer conferenceId;
    private String conferenceName;
    private LocalDate submissionDeadline;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;
    private String field;
    private String resolutionStatus;
    private String academicYear;
    private String notes;

    public Integer getConferenceId() { return conferenceId; }
    public void setConferenceId(Integer conferenceId) { this.conferenceId = conferenceId; }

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
}
