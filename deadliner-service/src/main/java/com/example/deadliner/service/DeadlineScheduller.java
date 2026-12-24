package com.example.deadliner.service;

import com.example.deadliner.enums.TaskStatus;
import com.example.deadliner.model.DeadlineEntity;
import com.example.deadliner.repository.DeadlineEntityRepositiory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.sql.Timestamp;
import java.time.*;
import java.util.List;

@Component
public class DeadlineScheduller {
    private final Logger log = LoggerFactory.getLogger(DeadlineScheduller.class);
    private final DeadlineEntityRepositiory deadlineEntityRepositiory;

    public DeadlineScheduller(DeadlineEntityRepositiory deadlineEntityRepositiory) {
        this.deadlineEntityRepositiory = deadlineEntityRepositiory;
    }

    @Scheduled(fixedDelay = 10000)
    public void checkStatus() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now(ZoneOffset.UTC));
        log.info("NOW IS: " + now);
        List<DeadlineEntity> deadlineEntities =
                deadlineEntityRepositiory.findExpired(now);
        for (DeadlineEntity entity : deadlineEntities) {
            log.info("----------------EXPIRED--------------------");
            entity.setTaskStatus(TaskStatus.EXPIRED);
            deadlineEntityRepositiory.save(entity);
            log.info("Status changed, taskId: {}", entity.getTaskId());
        }
    }
}
