package com.example.task_service.repository;

import com.example.task_service.dto.OutboxTaskEntity;
import com.example.task_service.enums.TaskStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxTaskRepository extends CrudRepository<OutboxTaskEntity,Long> {
    List<OutboxTaskEntity> findAllByStatus(TaskStatus status);
}
