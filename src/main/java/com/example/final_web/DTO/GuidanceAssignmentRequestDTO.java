package com.example.final_web.dto;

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

    @NotNull(message = "Giảng viên hướng dẫn không được để trống")
    private Integer advisorId;

    @NotBlank(message = "Mã sinh viên không được để trống")
    private String studentCode;

    private Integer projectId;

    private String courseCode;

    @NotBlank(message = "Loại hướng dẫn không được để trống")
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
