package com.example.deadliner.repository;

import com.example.deadliner.enums.OutboxStatus;
import com.example.deadliner.model.OutboxEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxRepository extends CrudRepository<OutboxEntity,Long> {
    List<OutboxEntity> findAllByOutboxStatus(OutboxStatus outboxStatus);
}
