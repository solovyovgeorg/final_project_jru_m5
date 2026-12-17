package com.example.task_service.service;

import com.example.task_service.dto.TaskCreateDto;
import com.example.task_service.enums.TaskStatus;
import com.example.task_service.exception.AccessException;
import com.example.task_service.exception.NoTaskException;
import com.example.task_service.model.Task;
import com.example.task_service.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Set;


@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task save(Task task) {
        return repository.save(task);
    }

    public List<Task> findByUserId(Long id) {
        return repository.findByUserId(id).orElseThrow(() -> new NoTaskException("Tasks not found"));
    }

    public Task getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoTaskException("Task not found"));
    }

    public Task createTaskByDto(TaskCreateDto dto, Long authorID) {
        Task task = new Task();
        task.setAuthorId(authorID);
        task.setCreatedAt(Timestamp.from(Instant.now()));
        task.setDeadline(dto.getDeadline());
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setTaskStatus(TaskStatus.ACTIVE);
        return repository.save(task);
    }

    public void deleteById(Long taskId) {
        repository.deleteById(taskId);
    }

    public List<Task> getByAuthorIdSort(Long id, String sortBy) {
        Set<String> available = Set.of("createdAt", "title", "taskStatus");
        if (!available.contains(sortBy)) {
            throw new AccessException("invalid parameter: " + sortBy);
        }
        Sort sort = Sort.by(sortBy);
       return repository.findByAuthorId(id, sort).orElseThrow(()-> new NoTaskException("Tasks not found"));
    }
}
