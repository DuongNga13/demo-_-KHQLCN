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
}
