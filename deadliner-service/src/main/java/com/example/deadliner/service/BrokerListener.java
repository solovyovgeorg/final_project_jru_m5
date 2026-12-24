package com.example.deadliner.service;

import com.example.deadliner.dto.TaskEvent;
import com.example.deadliner.model.DeadlineEntity;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BrokerListener {
private final DeadlineService service;

    public BrokerListener(DeadlineService service) {
        this.service = service;
    }

    @RabbitListener(queues = "task.created.queue")
    public void handleTaskChangeStatus(TaskEvent event) {
       DeadlineEntity deadlineEntity = new DeadlineEntity();
       deadlineEntity.setTaskId(event.getTaskId());
       deadlineEntity.setDeadline(event.getDeadline());
       deadlineEntity.setTaskStatus(event.getStatus());
       service.save(deadlineEntity);

    }

}
