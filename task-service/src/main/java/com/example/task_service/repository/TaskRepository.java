package com.example.task_service.repository;


import com.example.task_service.model.Task;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends CrudRepository<Task, Long> {
    Optional<List<Task>> findByUserId(Long id);

    Optional<List<Task>> findByAuthorId(Long id, Sort sort);
}
