package com.example.deadliner.service;

import com.example.deadliner.dto.TaskEvent;
import com.example.deadliner.model.DeadlineEntity;
import com.example.deadliner.model.IdempotencyEntity;
import com.example.deadliner.repository.DeadlineEntityRepositiory;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;


@Component
public class BrokerListener {
    private final Logger log = LoggerFactory.getLogger(BrokerListener.class);
    private final MeterRegistry meterRegistry;
    private final IdempotencyService idempotencyService;
    private final DeadlineEntityRepositiory deadlineEntityRepositiory;

    public BrokerListener(MeterRegistry meterRegistry, IdempotencyService idempotencyService, DeadlineEntityRepositiory deadlineEntityRepositiory) {
        this.meterRegistry = meterRegistry;
        this.idempotencyService = idempotencyService;
        this.deadlineEntityRepositiory = deadlineEntityRepositiory;
    }

    @RabbitListener(queues = "task.created.queue")
    @Transactional
    public void handleTaskCreatedEvent(TaskEvent event) {
        IdempotencyEntity idempotencyEntity = new IdempotencyEntity(event.getId());

        if (!idempotencyService.save(idempotencyEntity)) {
            log.debug("UUID: {} of event is exist, dublicate event detected", event.getId());
            meterRegistry.counter("deadliner.duplicate_events").increment();
            return;
        }
        DeadlineEntity deadlineEntity = new DeadlineEntity();
        deadlineEntity.setTaskId(event.getTaskId());
        deadlineEntity.setDeadline(event.getDeadline());
        deadlineEntity.setTaskStatus(event.getStatus());

        deadlineEntityRepositiory.save(deadlineEntity);
        meterRegistry.counter("deadliner.event.received").increment();
        log.debug("Deadline entity with task id: {} saved", deadlineEntity.getTaskId());

    }
}
