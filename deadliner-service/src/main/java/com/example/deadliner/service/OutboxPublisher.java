package com.example.deadliner.service;

import com.example.deadliner.dto.TaskEvent;
import com.example.deadliner.enums.OutboxStatus;
import com.example.deadliner.enums.TaskStatus;
import com.example.deadliner.model.OutboxEntity;
import com.example.deadliner.repository.OutboxRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.UUID;

/** Публикует по расписанию события в брокер, на основании данных из таблицы аутбокса */
@Component
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final MeterRegistry meterRegistry;

    public OutboxPublisher(
            OutboxRepository outboxRepository, RabbitTemplate rabbitTemplate, MeterRegistry meterRegistry) {

        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.meterRegistry = meterRegistry;
    }

    @Scheduled(fixedDelay = 1000)
    public void publishEvents() {

        List<OutboxEntity> outboxEntities =
                outboxRepository.findAllByOutboxStatus(OutboxStatus.PROCESS);
        for (OutboxEntity entity : outboxEntities) {
            try {
                TaskEvent event = new TaskEvent();
                event.setId(UUID.randomUUID());
                event.setTaskId(entity.getTaskId());
                event.setStatus(TaskStatus.EXPIRED);
                rabbitTemplate.convertAndSend(
                        "task.exchange",
                        "task.changestatus",event
                        );

                entity.setOutboxStatus(OutboxStatus.SENT);
                outboxRepository.save(entity);
                meterRegistry.counter("deadliner.event.emission").increment();
                log.info("Send to rabbit(change status) event with task_id: {}", entity.getTaskId());

            } catch (Exception e) {
                log.error("NOT SEND TO RABBIT, CAUSE: {}",e.getMessage());
                meterRegistry.counter("deadliner.event.emission_fault").increment();
                entity.setOutboxStatus(OutboxStatus.PROCESS);
                outboxRepository.save(entity);
            }

        }
    }
}
