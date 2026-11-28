package com.example.final_web.entity;
import com.example.final_web.dto.StudentRequestDTO;
import com.example.final_web.dto.StudentResponseDTO;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @Column(name = "student_code", length = 20)
    private String studentCode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "class_name", nullable = false, length = 50)
    private String className;

    @Column(name = "cohort", nullable = false, length = 50)
    private String cohort;

    @Column(name = "major", nullable = false, length = 100)
    private String major;

    @Column(name = "schedule_info", columnDefinition = "TEXT")
    private String scheduleInfo;

    @Column(name = "gpa", precision = 3, scale = 2)
    private BigDecimal gpa;

    @Column(name = "graduation_requirements", length = 50)
    private String graduationRequirements; // Đã đạt, Chưa đạt, Đang chờ duyệt

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // ==================== MAPPER METHODS ====================
    public static Student toEntity(StudentRequestDTO dto, User user) {
        if (dto == null) return null;
        Student student = new Student();
        student.setStudentCode(dto.getStudentCode());
        student.setUser(user);
        student.setClassName(dto.getClassName());
        student.setCohort(dto.getCohort());
        student.setMajor(dto.getMajor());
        student.setScheduleInfo(dto.getScheduleInfo());
        student.setGpa(dto.getGpa());
        student.setGraduationRequirements(dto.getGraduationRequirements() != null ? dto.getGraduationRequirements() : "Đang chờ duyệt");
        return student;
    }

    public static StudentResponseDTO toDTO(Student entity) {
        if (entity == null) return null;
        StudentResponseDTO dto = new StudentResponseDTO();
        dto.setStudentCode(entity.getStudentCode());
        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getUserId());
            dto.setUserFullName(entity.getUser().getFullName());
            dto.setUserEmail(entity.getUser().getEmail());
        }
        dto.setClassName(entity.getClassName());
        dto.setCohort(entity.getCohort());
        dto.setMajor(entity.getMajor());
        dto.setScheduleInfo(entity.getScheduleInfo());
        dto.setGpa(entity.getGpa());
        dto.setGraduationRequirements(entity.getGraduationRequirements());
        return dto;
    }

    public static void updateEntity(Student entity, StudentRequestDTO dto, User user) {
        if (entity == null || dto == null) return;
        if (user != null) entity.setUser(user);
        if (dto.getClassName() != null) entity.setClassName(dto.getClassName());
        if (dto.getCohort() != null) entity.setCohort(dto.getCohort());
        if (dto.getMajor() != null) entity.setMajor(dto.getMajor());
        if (dto.getScheduleInfo() != null) entity.setScheduleInfo(dto.getScheduleInfo());
        if (dto.getGpa() != null) entity.setGpa(dto.getGpa());
        if (dto.getGraduationRequirements() != null) entity.setGraduationRequirements(dto.getGraduationRequirements());
    }
}
