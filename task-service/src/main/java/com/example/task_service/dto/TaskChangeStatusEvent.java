package com.example.task_service.dto;

import com.example.task_service.enums.TaskStatus;

public class TaskChangeStatusEvent {
    private Long taskId;
    private Long authorId;
    private TaskStatus taskStatus;

    public TaskChangeStatusEvent() {
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public TaskStatus getTaskStatus() {
        return taskStatus;
    }

    public void setTaskStatus(TaskStatus taskStatus) {
        this.taskStatus = taskStatus;
    }
}
