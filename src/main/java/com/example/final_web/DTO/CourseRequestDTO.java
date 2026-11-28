package com.example.final_web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRequestDTO {

    @NotBlank(message = "Mã môn học không được để trống")
    private String courseCode;

    @NotBlank(message = "Tên môn học không được để trống")
    private String courseName;

    private String educationLevel; // Thạc sĩ, Đại học

    private String academicYear; // 2025–2026

    private String evaluationNotes;
}
