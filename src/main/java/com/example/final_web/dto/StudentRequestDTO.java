package com.example.final_web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentRequestDTO {

    @NotBlank(message = "Mã sinh viên không được để trống")
    private String studentCode;

    @NotNull(message = "User ID liên kết không được để trống")
    private Integer userId;

    @NotBlank(message = "Lớp không được để trống")
    private String className;

    @NotBlank(message = "Khóa học không được để trống")
    private String cohort;

    @NotBlank(message = "Chuyên ngành không được để trống")
    private String major;

    private String scheduleInfo;

    @DecimalMin(value = "0.00", message = "GPA tối thiểu 0.00")
    @DecimalMax(value = "4.00", message = "GPA tối đa 4.00")
    private BigDecimal gpa;

    private String graduationRequirements; // Đã đạt, Chưa đạt, Đang chờ duyệt

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getCohort() { return cohort; }
    public void setCohort(String cohort) { this.cohort = cohort; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public String getScheduleInfo() { return scheduleInfo; }
    public void setScheduleInfo(String scheduleInfo) { this.scheduleInfo = scheduleInfo; }

    public BigDecimal getGpa() { return gpa; }
    public void setGpa(BigDecimal gpa) { this.gpa = gpa; }

    public String getGraduationRequirements() { return graduationRequirements; }
    public void setGraduationRequirements(String graduationRequirements) { this.graduationRequirements = graduationRequirements; }
}
