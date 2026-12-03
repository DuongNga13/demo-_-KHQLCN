package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuidanceAssignmentRequestDTO {

    @NotNull(message = MessageConstants.VAL_ADVISOR_REQUIRED)
    private Integer advisorId;

    @NotBlank(message = MessageConstants.VAL_STUDENT_CODE_REQUIRED)
    private String studentCode;

    private Integer projectId;

    private String courseCode;

    @NotBlank(message = MessageConstants.VAL_GUIDANCE_TYPE_REQUIRED)
    private String guidanceType; // Hướng dẫn Cao học, Hướng dẫn Đại học

    private String topicTitle; // Tên luận văn / Đồ án

    private LocalDate deadline;

    private LocalDate defenseDate;

    private LocalDate assignmentDate;

    private LocalDate advisorAssignDate;

    private String status; // Đang thực hiện, Chờ bảo vệ, Đã bảo vệ

    private String language;

    private String academicYear;

    private Integer progress;

    private BigDecimal score;

    private String evaluationNotes;
}
