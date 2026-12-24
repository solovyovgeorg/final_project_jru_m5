package com.example.task_service.service;
import com.example.task_service.dto.OutboxTaskEntity;
import com.example.task_service.dto.TaskEvent;
import com.example.task_service.enums.TaskStatus;
import com.example.task_service.repository.OutboxTaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class OutboxPublisher {

    private final OutboxTaskRepository outboxTaskRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    public OutboxPublisher(
            OutboxTaskRepository outboxTaskRepository, RabbitTemplate rabbitTemplate) {
        this.outboxTaskRepository = outboxTaskRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelay = 1000)
    public void publishEvents() {

        List<OutboxTaskEntity> outboxTasks =
                outboxTaskRepository.findAllByStatus(TaskStatus.NEW);

        for (OutboxTaskEntity outboxTask : outboxTasks) {
            try {
                rabbitTemplate.convertAndSend(
                        "task.exchange",
                        "task.created",
                        new TaskEvent(
                        outboxTask.getId(),
                        outboxTask.getTaskId(),
                        outboxTask.getDeadline(),
                        outboxTask.getStatus()));

                outboxTask.setStatus(TaskStatus.ACTIVE);

            } catch (Exception e) {
                log.error("NOT SEND TO RABBIT, CAUSE: {}",e.getMessage());
                outboxTask.setStatus(TaskStatus.NEW);
            }
            outboxTaskRepository.save(outboxTask);
            log.info("Send to rabbit task with id: {}", outboxTask.getId());
        }
    }
}