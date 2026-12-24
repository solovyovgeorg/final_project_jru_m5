package com.example.task_service.dto;


import com.example.task_service.enums.TaskStatus;
import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "outbox")
public class OutboxTaskEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "task_id")
    private Long taskId;
    @Column(name = "author_id")
    private Long authorId;
    @Column(name = "deadline")
    private Timestamp deadline;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private TaskStatus status;

    public OutboxTaskEntity() {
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

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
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
