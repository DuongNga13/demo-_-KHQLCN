package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRequestDTO {

    @NotBlank(message = MessageConstants.VAL_COURSE_CODE_REQUIRED)
    private String courseCode;

    @NotBlank(message = MessageConstants.VAL_COURSE_NAME_REQUIRED)
    private String courseName;

    private String educationLevel; // Thạc sĩ, Đại học

    private String academicYear; // 2025–2026

    private String evaluationNotes;
}
