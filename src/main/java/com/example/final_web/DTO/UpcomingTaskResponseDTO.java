package com.example.final_web.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpcomingTaskResponseDTO {
    private Integer taskId;
    private String taskName;
    private String managementModule;
    private Integer assignedToId;
    private String assignedPersonName;
    private LocalDate dueDate;
    private String status;
    private String notes;
}
