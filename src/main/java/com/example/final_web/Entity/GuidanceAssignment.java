package com.example.final_web.entity;
import com.example.final_web.dto.GuidanceAssignmentRequestDTO;
import com.example.final_web.dto.GuidanceAssignmentResponseDTO;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "guidance_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuidanceAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assignment_id")
    private Integer assignmentId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "advisor_id", nullable = false)
    private User advisor;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_code", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id")
    private ResearchProject project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "course_code")
    private Course course;

    @Column(name = "guidance_type", nullable = false, length = 100)
    private String guidanceType; // Hướng dẫn Cao học, Hướng dẫn Đại học

    @Column(name = "topic_title", length = 255)
    private String topicTitle; // Tên luận văn / Tên đồ án

    @Column(name = "deadline")
    private LocalDate deadline;

    @Column(name = "defense_date")
    private LocalDate defenseDate;

    @Column(name = "assignment_date")
    private LocalDate assignmentDate; // Ngày giao đồ án

    @Column(name = "advisor_assign_date")
    private LocalDate advisorAssignDate; // Ngày giảng viên hướng dẫn

    @Column(name = "status", length = 50)
    private String status; // Đang thực hiện, Chờ bảo vệ, Đã bảo vệ

    @Column(name = "language", length = 50)
    private String language; // Tiếng Việt, Tiếng Anh

    @Column(name = "academic_year", length = 50)
    private String academicYear; // 2025–2026

    @Column(name = "progress")
    private Integer progress; // 0 - 100

    @Column(name = "score", precision = 4, scale = 2)
    private BigDecimal score;

    @Column(name = "evaluation_notes", columnDefinition = "TEXT")
    private String evaluationNotes;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // ==================== MAPPER METHODS ====================
    public static GuidanceAssignment toEntity(GuidanceAssignmentRequestDTO dto, User advisor, Student student, ResearchProject project, Course course) {
        if (dto == null) return null;
        GuidanceAssignment assignment = new GuidanceAssignment();
        assignment.setAdvisor(advisor);
        assignment.setStudent(student);
        assignment.setProject(project);
        assignment.setCourse(course);
        assignment.setGuidanceType(dto.getGuidanceType());
        assignment.setTopicTitle(dto.getTopicTitle());
        assignment.setDeadline(dto.getDeadline());
        assignment.setDefenseDate(dto.getDefenseDate());
        assignment.setAssignmentDate(dto.getAssignmentDate());
        assignment.setAdvisorAssignDate(dto.getAdvisorAssignDate());
        assignment.setStatus(dto.getStatus() != null ? dto.getStatus() : "Đang thực hiện");
        assignment.setLanguage(dto.getLanguage());
        assignment.setAcademicYear(dto.getAcademicYear());
        assignment.setProgress(dto.getProgress() != null ? dto.getProgress() : 0);
        assignment.setScore(dto.getScore());
        assignment.setEvaluationNotes(dto.getEvaluationNotes());
        return assignment;
    }

    public static GuidanceAssignmentResponseDTO toDTO(GuidanceAssignment entity) {
        if (entity == null) return null;
        GuidanceAssignmentResponseDTO dto = new GuidanceAssignmentResponseDTO();
        dto.setAssignmentId(entity.getAssignmentId());
        if (entity.getAdvisor() != null) {
            dto.setAdvisorId(entity.getAdvisor().getUserId());
            dto.setAdvisorName(entity.getAdvisor().getFullName());
        }
        if (entity.getStudent() != null) {
            dto.setStudentCode(entity.getStudent().getStudentCode());
            dto.setStudentClass(entity.getStudent().getClassName());
            if (entity.getStudent().getUser() != null) {
                dto.setStudentName(entity.getStudent().getUser().getFullName());
            }
        }
        if (entity.getProject() != null) {
            dto.setProjectId(entity.getProject().getProjectId());
            dto.setProjectTitle(entity.getProject().getProjectTitle());
        }
        if (entity.getCourse() != null) {
            dto.setCourseCode(entity.getCourse().getCourseCode());
            dto.setCourseName(entity.getCourse().getCourseName());
        }
        dto.setGuidanceType(entity.getGuidanceType());
        dto.setTopicTitle(entity.getTopicTitle());
        dto.setDeadline(entity.getDeadline());
        dto.setDefenseDate(entity.getDefenseDate());
        dto.setAssignmentDate(entity.getAssignmentDate());
        dto.setAdvisorAssignDate(entity.getAdvisorAssignDate());
        dto.setStatus(entity.getStatus());
        dto.setLanguage(entity.getLanguage());
        dto.setAcademicYear(entity.getAcademicYear());
        dto.setProgress(entity.getProgress());
        dto.setScore(entity.getScore());
        dto.setEvaluationNotes(entity.getEvaluationNotes());
        return dto;
    }

    public static void updateEntity(GuidanceAssignment entity, GuidanceAssignmentRequestDTO dto, User advisor, Student student, ResearchProject project, Course course) {
        if (entity == null || dto == null) return;
        if (advisor != null) entity.setAdvisor(advisor);
        if (student != null) entity.setStudent(student);
        if (project != null) entity.setProject(project);
        if (course != null) entity.setCourse(course);
        if (dto.getGuidanceType() != null) entity.setGuidanceType(dto.getGuidanceType());
        if (dto.getTopicTitle() != null) entity.setTopicTitle(dto.getTopicTitle());
        if (dto.getDeadline() != null) entity.setDeadline(dto.getDeadline());
        if (dto.getDefenseDate() != null) entity.setDefenseDate(dto.getDefenseDate());
        if (dto.getAssignmentDate() != null) entity.setAssignmentDate(dto.getAssignmentDate());
        if (dto.getAdvisorAssignDate() != null) entity.setAdvisorAssignDate(dto.getAdvisorAssignDate());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
        if (dto.getLanguage() != null) entity.setLanguage(dto.getLanguage());
        if (dto.getAcademicYear() != null) entity.setAcademicYear(dto.getAcademicYear());
        if (dto.getProgress() != null) entity.setProgress(dto.getProgress());
        if (dto.getScore() != null) entity.setScore(dto.getScore());
        if (dto.getEvaluationNotes() != null) entity.setEvaluationNotes(dto.getEvaluationNotes());
    }
}
