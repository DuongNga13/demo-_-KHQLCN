package com.example.final_web.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponseDTO {
    private String courseCode;
    private String courseName;
    private String educationLevel;
    private String academicYear;
    private String evaluationNotes;
}
