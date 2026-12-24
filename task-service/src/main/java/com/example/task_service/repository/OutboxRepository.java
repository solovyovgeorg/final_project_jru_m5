package com.example.task_service.repository;

import com.example.task_service.model.OutboxEntity;
import com.example.task_service.enums.OutboxStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxRepository extends CrudRepository<OutboxEntity, Long> {
    List<OutboxEntity> findAllByOutboxStatus(OutboxStatus outboxStatus);
}
