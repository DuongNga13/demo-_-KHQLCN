package com.example.final_web.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponseDTO {
    private String studentCode;
    private Integer userId;
    private String userFullName;
    private String userEmail;
    private String className;
    private String cohort;
    private String major;
    private String scheduleInfo;
    private BigDecimal gpa;
    private String graduationRequirements;

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUserFullName() { return userFullName; }
    public void setUserFullName(String userFullName) { this.userFullName = userFullName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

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
