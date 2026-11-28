package com.example.final_web.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuidanceAssignmentResponseDTO {
    private Integer assignmentId;
    private Integer advisorId;
    private String advisorName;
    private String studentCode;
    private String studentName;
    private String studentClass;
    private Integer projectId;
    private String projectTitle;
    private String courseCode;
    private String courseName;
    private String guidanceType;
    private String topicTitle;
    private LocalDate deadline;
    private LocalDate defenseDate;
    private LocalDate assignmentDate;
    private LocalDate advisorAssignDate;
    private String status;
    private String language;
    private String academicYear;
    private Integer progress;
    private BigDecimal score;
    private String evaluationNotes;
}
