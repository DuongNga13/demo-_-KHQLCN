package com.example.final_web.dto;

import com.example.final_web.common.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpcomingTaskRequestDTO {

    @NotBlank(message = MessageConstants.VAL_TASK_NAME_REQUIRED)
    private String taskName;

    private String managementModule; // Công bố khoa học, Quản lý đề tài

    private Integer assignedToId;

    private String assignedPersonName;

    private LocalDate dueDate;

    private String status; // Cần bổ sung, Đang thực hiện, Hoàn thành

    private String notes;
}
