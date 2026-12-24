package com.example.deadliner.service;

import com.example.deadliner.enums.OutboxStatus;
import com.example.deadliner.model.DeadlineEntity;
import com.example.deadliner.model.OutboxEntity;
import com.example.deadliner.repository.OutboxRepository;
import org.springframework.stereotype.Service;

@Service
public class OutboxService {
    private final OutboxRepository outboxRepository;

    public OutboxService(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    public void saveAsOutbox(DeadlineEntity deadlineEntity) {
       OutboxEntity outboxEntity = new OutboxEntity();
       outboxEntity.setOutboxStatus(OutboxStatus.PROCESS);
       outboxEntity.setTaskStatus(deadlineEntity.getTaskStatus());
       outboxEntity.setTaskId(deadlineEntity.getTaskId());
       outboxRepository.save(outboxEntity);
   }
}
