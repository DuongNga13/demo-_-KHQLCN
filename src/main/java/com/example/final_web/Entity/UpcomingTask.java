package com.example.final_web.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import com.example.final_web.dto.UpcomingTaskRequestDTO;
import com.example.final_web.dto.UpcomingTaskResponseDTO;

@Entity
@Table(name = "upcoming_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpcomingTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Integer taskId;

    @Column(name = "task_name", nullable = false, length = 255)
    private String taskName;

    @Column(name = "management_module", length = 100)
    private String managementModule; // Công bố khoa học, Quản lý đề tài

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;

    @Column(name = "assigned_person_name", length = 100)
    private String assignedPersonName;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "status", length = 50)
    private String status; // Cần bổ sung, Đang thực hiện, Hoàn thành

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // Explicit Getters and Setters
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer taskId) { this.taskId = taskId; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getManagementModule() { return managementModule; }
    public void setManagementModule(String managementModule) { this.managementModule = managementModule; }

    public User getAssignedTo() { return assignedTo; }
    public void setAssignedTo(User assignedTo) { this.assignedTo = assignedTo; }

    public String getAssignedPersonName() { return assignedPersonName; }
    public void setAssignedPersonName(String assignedPersonName) { this.assignedPersonName = assignedPersonName; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // ==================== MAPPER METHODS ====================
    public static UpcomingTask toEntity(UpcomingTaskRequestDTO dto, User assignedTo) {
        if (dto == null) return null;
        UpcomingTask task = new UpcomingTask();
        task.setTaskName(dto.getTaskName());
        task.setManagementModule(dto.getManagementModule());
        task.setAssignedTo(assignedTo);
        task.setAssignedPersonName(dto.getAssignedPersonName() != null ? dto.getAssignedPersonName() : (assignedTo != null ? assignedTo.getFullName() : null));
        task.setDueDate(dto.getDueDate());
        task.setStatus(dto.getStatus() != null ? dto.getStatus() : "Đang thực hiện");
        task.setNotes(dto.getNotes());
        return task;
    }

    public static UpcomingTaskResponseDTO toDTO(UpcomingTask entity) {
        if (entity == null) return null;
        UpcomingTaskResponseDTO dto = new UpcomingTaskResponseDTO();
        dto.setTaskId(entity.getTaskId());
        dto.setTaskName(entity.getTaskName());
        dto.setManagementModule(entity.getManagementModule());
        if (entity.getAssignedTo() != null) {
            dto.setAssignedToId(entity.getAssignedTo().getUserId());
            dto.setAssignedPersonName(entity.getAssignedTo().getFullName());
        } else {
            dto.setAssignedPersonName(entity.getAssignedPersonName());
        }
        dto.setDueDate(entity.getDueDate());
        dto.setStatus(entity.getStatus());
        dto.setNotes(entity.getNotes());
        return dto;
    }

    public static void updateEntity(UpcomingTask entity, UpcomingTaskRequestDTO dto, User assignedTo) {
        if (entity == null || dto == null) return;
        if (dto.getTaskName() != null) entity.setTaskName(dto.getTaskName());
        if (dto.getManagementModule() != null) entity.setManagementModule(dto.getManagementModule());
        if (assignedTo != null) entity.setAssignedTo(assignedTo);
        if (dto.getAssignedPersonName() != null) entity.setAssignedPersonName(dto.getAssignedPersonName());
        if (dto.getDueDate() != null) entity.setDueDate(dto.getDueDate());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
        if (dto.getNotes() != null) entity.setNotes(dto.getNotes());
    }
}
