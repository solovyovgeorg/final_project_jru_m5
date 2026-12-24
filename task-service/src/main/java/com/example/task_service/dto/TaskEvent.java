package com.example.task_service.dto;

import com.example.task_service.enums.TaskStatus;

import java.sql.Timestamp;

public class TaskEvent {
    private Long id;
    private Long taskId;
    private Timestamp deadline;
    private TaskStatus status;

    public TaskEvent(Long id, Long taskId, Timestamp deadline, TaskStatus status) {
        this.id = id;
        this.taskId = taskId;
        this.deadline = deadline;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Timestamp getDeadline() {
        return deadline;
    }

    public void setDeadline(Timestamp deadline) {
        this.deadline = deadline;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
