package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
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

    @NotBlank(message = MessageConstants.VAL_STUDENT_CODE_REQUIRED)
    private String studentCode;

    @NotNull(message = MessageConstants.VAL_USER_ID_REQUIRED)
    private Integer userId;

    @NotBlank(message = MessageConstants.VAL_CLASS_NAME_REQUIRED)
    private String className;

    @NotBlank(message = MessageConstants.VAL_COHORT_REQUIRED)
    private String cohort;

    @NotBlank(message = MessageConstants.VAL_MAJOR_REQUIRED)
    private String major;

    private String scheduleInfo;

    @DecimalMin(value = "0.00", message = MessageConstants.VAL_GPA_MIN)
    @DecimalMax(value = "4.00", message = MessageConstants.VAL_GPA_MAX)
    private BigDecimal gpa;

    private String graduationRequirements; // Đã đạt, Chưa đạt, Đang chờ duyệt
}
