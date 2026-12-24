package com.example.task_service.service;
import com.example.task_service.model.OutboxEntity;
import com.example.task_service.model.TaskEvent;
import com.example.task_service.enums.OutboxStatus;
import com.example.task_service.repository.OutboxRepository;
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

    public OutboxPublisher(
            OutboxRepository outboxRepository, RabbitTemplate rabbitTemplate) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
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
                log.info("Send to rabbit task with id: {}", entity.getId());
            } catch (Exception e) {
                log.error("NOT SEND TO RABBIT, CAUSE: {}",e.getMessage());
                entity.setOutboxStatus(OutboxStatus.PROCESS);
            }
            outboxRepository.save(entity);
        }
    }
}