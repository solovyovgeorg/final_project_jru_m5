package com.example.task_service.service;
import com.example.task_service.model.OutboxEntity;
import com.example.task_service.model.TaskEvent;
import com.example.task_service.enums.OutboxStatus;
import com.example.task_service.repository.OutboxRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.UUID;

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
                event.setStatus(entity.getTaskStatus());
                event.setDeadline(entity.getDeadline());

                rabbitTemplate.convertAndSend(
                        "task.exchange",
                        "task.created",
                        event
                );

                entity.setOutboxStatus(OutboxStatus.SENT);
                log.info("Send to event task.created (task id: {})", entity.getId());
                meterRegistry.counter("task.event.emission").increment();

            } catch (Exception e) {
                log.error("Event (task id {}) not send, CAUSE: {}",entity.getTaskId(),e.getMessage());
                entity.setOutboxStatus(OutboxStatus.PROCESS);
                meterRegistry.counter("task.event.emission_fault").increment();
            }
            outboxRepository.save(entity);
        }
    }
}