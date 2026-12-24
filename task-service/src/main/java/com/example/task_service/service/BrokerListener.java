package com.example.task_service.service;

import com.example.task_service.model.TaskEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BrokerListener {
    private final TaskService taskService;

    public BrokerListener(TaskService taskService) {
        this.taskService = taskService;
    }

    /** При обработке изменения статуса посчитал что проверка иденпотентности не потребуется */
    @RabbitListener(queues = "task.changestatus.queue")
    public void handleTaskChangeStatus(TaskEvent event) {
       taskService.changeStatusById(event.getTaskId(),event.getStatus());
    }

}
