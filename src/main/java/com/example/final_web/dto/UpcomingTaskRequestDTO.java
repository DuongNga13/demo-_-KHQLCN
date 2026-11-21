package com.example.final_web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpcomingTaskRequestDTO {

    @NotBlank(message = "Tên công việc không được để trống")
    private String taskName;

    private String managementModule; // Công bố khoa học, Quản lý đề tài

    private Integer assignedToId;

    private String assignedPersonName;

    private LocalDate dueDate;

    private String status; // Cần bổ sung, Đang thực hiện, Hoàn thành

    private String notes;

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getManagementModule() { return managementModule; }
    public void setManagementModule(String managementModule) { this.managementModule = managementModule; }

    public Integer getAssignedToId() { return assignedToId; }
    public void setAssignedToId(Integer assignedToId) { this.assignedToId = assignedToId; }

    public String getAssignedPersonName() { return assignedPersonName; }
    public void setAssignedPersonName(String assignedPersonName) { this.assignedPersonName = assignedPersonName; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
