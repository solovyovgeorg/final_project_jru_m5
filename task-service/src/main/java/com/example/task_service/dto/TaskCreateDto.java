package com.example.task_service.dto;

import jakarta.validation.constraints.NotBlank;

import java.sql.Timestamp;

public class TaskCreateDto {
    @NotBlank(message = "Title must not be blank")
    private String title;
    @NotBlank(message = "description must not be blank")
    private String description;
    private Timestamp deadline;

    public TaskCreateDto() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getDeadline() {
        return deadline;
    }

    public void setDeadline(Timestamp deadline) {
        this.deadline = deadline;
    }
}
