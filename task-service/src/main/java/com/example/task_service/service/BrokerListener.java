package com.example.task_service.service;

import com.example.task_service.model.TaskEvent;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BrokerListener {
    private final TaskService taskService;
    private final Logger log = LoggerFactory.getLogger(BrokerListener.class);
    private final MeterRegistry meterRegistry;

    public BrokerListener(TaskService taskService, MeterRegistry meterRegistry) {
        this.taskService = taskService;
        this.meterRegistry = meterRegistry;
    }

    /**
     * При обработке изменения статуса посчитал что проверка иденпотентности не потребуется
     */
    @RabbitListener(queues = "task.changestatus.queue")
    public void handleTaskChangeStatus(TaskEvent event) {
        taskService.changeStatusById(event.getTaskId(), event.getStatus());
        log.info("Recieved event (taskID: {}) to change status {}", event.getTaskId(), event.getStatus());
        meterRegistry.counter("task.event.recieved").increment();
    }

}
