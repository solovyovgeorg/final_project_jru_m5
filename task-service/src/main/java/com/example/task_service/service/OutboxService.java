package com.example.task_service.service;

import com.example.task_service.model.OutboxEntity;
import com.example.task_service.enums.OutboxStatus;
import com.example.task_service.enums.TaskStatus;
import com.example.task_service.model.Task;
import com.example.task_service.repository.OutboxRepository;
import org.springframework.stereotype.Service;

@Service
public class OutboxService {
    private final OutboxRepository repository;

    public OutboxService(OutboxRepository repository) {
        this.repository = repository;
    }
    public OutboxEntity saveOutboxEntityByTask(Task task) {
        OutboxEntity outboxEntity = new OutboxEntity();
        outboxEntity.setTaskId(task.getId());
        outboxEntity.setAuthorId(task.getAuthorId());
        outboxEntity.setTaskStatus(TaskStatus.ACTIVE);
        outboxEntity.setDeadline(task.getDeadline());
        outboxEntity.setOutboxStatus(OutboxStatus.PROCESS);
        return repository.save(outboxEntity);
    }
}
