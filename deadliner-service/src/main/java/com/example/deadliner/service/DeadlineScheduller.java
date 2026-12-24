package com.example.deadliner.service;
import com.example.deadliner.enums.TaskStatus;
import com.example.deadliner.model.DeadlineEntity;
import com.example.deadliner.repository.DeadlineEntityRepositiory;
import jakarta.transaction.Transactional;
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
    private final OutboxService outboxService;


    public DeadlineScheduller(DeadlineEntityRepositiory deadlineEntityRepositiory, OutboxService outboxService) {
        this.deadlineEntityRepositiory = deadlineEntityRepositiory;
        this.outboxService = outboxService;
    }
    @Transactional
    @Scheduled(fixedDelay = 10000)
    public void checkStatus() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now(ZoneOffset.UTC));

        List<DeadlineEntity> deadlineEntities =
                deadlineEntityRepositiory.findExpired(now);

        for (DeadlineEntity entity : deadlineEntities) {
            entity.setTaskStatus(TaskStatus.ARCHIVED);
            DeadlineEntity deadlineEntity = deadlineEntityRepositiory.save(entity);
            outboxService.saveAsOutbox(deadlineEntity);
            log.info("Status changed, taskId: {}", entity.getTaskId());
            log.debug("outboxEntity created, taskId: {}", entity.getTaskId());
        }
    }
}
