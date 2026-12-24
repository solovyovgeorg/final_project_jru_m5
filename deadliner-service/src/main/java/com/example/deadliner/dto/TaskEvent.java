package com.example.deadliner.dto;

import com.example.deadliner.enums.TaskStatus;
import java.sql.Timestamp;
import java.util.UUID;

public class TaskEvent {
    private UUID id;
    private Long taskId;
    private Timestamp deadline;
    private TaskStatus status;

    public TaskEvent() {
    }

    public TaskEvent(UUID id, Long taskId, Long authorId, Timestamp deadline, TaskStatus status) {
        this.id = id;
        this.taskId = taskId;
        this.deadline = deadline;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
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
