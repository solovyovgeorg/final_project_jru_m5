package com.example.task_service.service;

import com.example.task_service.dto.TaskChangeStatusEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BrokerListener {
    private final TaskService taskService;

    public BrokerListener(TaskService taskService) {
        this.taskService = taskService;
    }

    @RabbitListener(queues = "task.changestatus.queue")
    public void handleTaskChangeStatus(TaskChangeStatusEvent event) {
       taskService.changeStatusById(event.getTaskId(),event.getTaskStatus());
    }

}
