package com.example.final_web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuidanceAssignmentRequestDTO {

    @NotNull(message = "Giảng viên hướng dẫn không được để trống")
    private Integer advisorId;

    @NotBlank(message = "Mã sinh viên không được để trống")
    private String studentCode;

    private Integer projectId;

    private String courseCode;

    @NotBlank(message = "Loại hướng dẫn không được để trống")
    private String guidanceType; // Hướng dẫn Cao học, Hướng dẫn Đại học

    private String topicTitle; // Tên luận văn / Đồ án

    private LocalDate deadline;

    private LocalDate defenseDate;

    private LocalDate assignmentDate;

    private LocalDate advisorAssignDate;

    private String status; // Đang thực hiện, Chờ bảo vệ, Đã bảo vệ

    private String language;

    private String academicYear;

    private Integer progress;

    private BigDecimal score;

    private String evaluationNotes;

    public Integer getAdvisorId() { return advisorId; }
    public void setAdvisorId(Integer advisorId) { this.advisorId = advisorId; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getGuidanceType() { return guidanceType; }
    public void setGuidanceType(String guidanceType) { this.guidanceType = guidanceType; }

    public String getTopicTitle() { return topicTitle; }
    public void setTopicTitle(String topicTitle) { this.topicTitle = topicTitle; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public LocalDate getDefenseDate() { return defenseDate; }
    public void setDefenseDate(LocalDate defenseDate) { this.defenseDate = defenseDate; }

    public LocalDate getAssignmentDate() { return assignmentDate; }
    public void setAssignmentDate(LocalDate assignmentDate) { this.assignmentDate = assignmentDate; }

    public LocalDate getAdvisorAssignDate() { return advisorAssignDate; }
    public void setAdvisorAssignDate(LocalDate advisorAssignDate) { this.advisorAssignDate = advisorAssignDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public String getEvaluationNotes() { return evaluationNotes; }
    public void setEvaluationNotes(String evaluationNotes) { this.evaluationNotes = evaluationNotes; }
}
