package com.example.final_web.Entity;

import jakarta.persistence.*;
import lombok.*;
import com.example.final_web.dto.CourseRequestDTO;
import com.example.final_web.dto.CourseResponseDTO;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @Column(name = "course_code", length = 20)
    private String courseCode;

    @Column(name = "course_name", nullable = false, length = 150)
    private String courseName;

    @Column(name = "education_level", length = 50)
    private String educationLevel; // Thạc sĩ, Đại học

    @Column(name = "academic_year", length = 50)
    private String academicYear; // 2025–2026

    @Column(name = "evaluation_notes", columnDefinition = "TEXT")
    private String evaluationNotes;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // Explicit Getters and Setters
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getEvaluationNotes() { return evaluationNotes; }
    public void setEvaluationNotes(String evaluationNotes) { this.evaluationNotes = evaluationNotes; }

    // ==================== MAPPER METHODS ====================
    public static Course toEntity(CourseRequestDTO dto) {
        if (dto == null) return null;
        Course course = new Course();
        course.setCourseCode(dto.getCourseCode());
        course.setCourseName(dto.getCourseName());
        course.setEducationLevel(dto.getEducationLevel());
        course.setAcademicYear(dto.getAcademicYear());
        course.setEvaluationNotes(dto.getEvaluationNotes());
        return course;
    }

    public static CourseResponseDTO toDTO(Course entity) {
        if (entity == null) return null;
        CourseResponseDTO dto = new CourseResponseDTO();
        dto.setCourseCode(entity.getCourseCode());
        dto.setCourseName(entity.getCourseName());
        dto.setEducationLevel(entity.getEducationLevel());
        dto.setAcademicYear(entity.getAcademicYear());
        dto.setEvaluationNotes(entity.getEvaluationNotes());
        return dto;
    }

    public static void updateEntity(Course entity, CourseRequestDTO dto) {
        if (entity == null || dto == null) return;
        if (dto.getCourseName() != null) entity.setCourseName(dto.getCourseName());
        if (dto.getEducationLevel() != null) entity.setEducationLevel(dto.getEducationLevel());
        if (dto.getAcademicYear() != null) entity.setAcademicYear(dto.getAcademicYear());
        if (dto.getEvaluationNotes() != null) entity.setEvaluationNotes(dto.getEvaluationNotes());
    }
}
