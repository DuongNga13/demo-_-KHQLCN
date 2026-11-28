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
}
