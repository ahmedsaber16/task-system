package com.system.task_management.dto;

import com.system.task_management.model.TaskStatus;
import java.time.LocalDateTime;

public class TaskRes {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime dueDate;
    private String assignedUserName;
    private Long assignedUserId;

    public TaskRes(Long id, String title, String description, TaskStatus status, LocalDateTime createdAt, LocalDateTime dueDate , String assignedUserName , Long assignedUserId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.dueDate = dueDate;
        this.assignedUserName = assignedUserName;
        this.assignedUserId = assignedUserId ;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public String getAssignedUserName() {
        return assignedUserName;
    }

    public Long getAssignedUserId() {
        return assignedUserId;
    }

    public void setAssignedUserId(Long assignedUserId) {
        this.assignedUserId = assignedUserId;
    }
}