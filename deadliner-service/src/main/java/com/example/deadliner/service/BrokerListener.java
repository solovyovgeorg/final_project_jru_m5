package com.example.deadliner.service;

import com.example.deadliner.dto.TaskEvent;
import com.example.deadliner.model.DeadlineEntity;
import com.example.deadliner.model.IdempotencyEntity;
import com.example.deadliner.repository.DeadlineEntityRepositiory;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;


@Component
public class BrokerListener {
    private static final Logger log = LoggerFactory.getLogger(BrokerListener.class);
    private final IdempotencyService idempotencyService;
    private final DeadlineEntityRepositiory deadlineEntityRepositiory;

    public BrokerListener(IdempotencyService idempotencyService, DeadlineEntityRepositiory deadlineEntityRepositiory) {
        this.idempotencyService = idempotencyService;
        this.deadlineEntityRepositiory = deadlineEntityRepositiory;
    }

    @RabbitListener(queues = "task.created.queue")
    @Transactional
    public void handleTaskCreatedEvent(TaskEvent event) {
        IdempotencyEntity idempotencyEntity = new IdempotencyEntity(event.getId());

        if (!idempotencyService.save(idempotencyEntity)) {
            log.debug("UUID: {} of event is exist, dublicate event detected", event.getId());
            return;
        }
        DeadlineEntity deadlineEntity = new DeadlineEntity();
        deadlineEntity.setTaskId(event.getTaskId());
        deadlineEntity.setDeadline(event.getDeadline());
        deadlineEntity.setTaskStatus(event.getStatus());

        deadlineEntityRepositiory.save(deadlineEntity);
        log.debug("Deadline entity with task id: {} saved", deadlineEntity.getTaskId());

    }
}
