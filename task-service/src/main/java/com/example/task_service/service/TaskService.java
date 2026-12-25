package com.example.task_service.service;

import com.example.task_service.model.OutboxEntity;
import com.example.task_service.dto.TaskCreateDto;
import com.example.task_service.enums.TaskStatus;
import com.example.task_service.exception.AccessException;
import com.example.task_service.exception.NoTaskException;
import com.example.task_service.model.Task;
import com.example.task_service.repository.TaskRepository;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;


@Service
public class TaskService {
    private final TaskRepository repository;
    private final OutboxService outboxService;
    private final Logger log = LoggerFactory.getLogger(TaskService.class);
    private final MeterRegistry meterRegistry;
    private final Set<String> availableSortEnvs = Set.of("createdAt", "title", "taskStatus");

    public TaskService(TaskRepository repository, OutboxService outboxService, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.outboxService = outboxService;
        this.meterRegistry = meterRegistry;
    }


    public Task getById(Long id) {
        log.debug("get task by Admin, taskId is: {}", id);
        return repository.findById(id).orElseThrow(() -> new NoTaskException(id.toString()));
    }

    public Task getByIdAndAuthorId(Long taskId, Long userId) {
        Task task = repository.findById(taskId).orElseThrow(()-> new NoTaskException(taskId.toString()));
        if (!task.getAuthorId().equals(userId)) {
            throw new AccessException("Not an author, access denied");
        }
        log.debug("get task by author, taskId is: {}", taskId);
        return task;
    }


    /** Транзакционно записывается в БД задача и аутбокс запись о создании задачи (для последующей отправки в брокер)*/
    @Transactional
    public Task createTaskByDto(TaskCreateDto dto, Long authorID) {
        Task task = repository.save(getTaskByCreateDto(dto,authorID));
        OutboxEntity outboxEntity = outboxService.saveOutboxEntityByTask(task);
        meterRegistry.counter("task.created").increment();
        log.info("create task, id: {}",task.getId());
        log.debug("create taskOutboxEntity, id: {}",outboxEntity.getId());
        return task;
    }

    public void deleteById(Long taskId) {
        log.info("deleting task by Admin, taskId: {}", taskId);
        repository.deleteById(taskId);
    }
    public void deleteByIdAndAuthorId(Long taskId, Long userId) {

        Long authorId = repository.findById(taskId).orElseThrow(()->new NoTaskException("not found task: " + taskId)).getAuthorId();
        if (!authorId.equals(userId)) {
            throw new AccessException("Not an author, access denied");
        }
        log.debug("deleting task by Author, taskId: {}", taskId);
        repository.deleteById(taskId);
    }
    public List<Task> getByAuthorIdSort(Long id, String sortBy) {
        log.debug("get tasks by author id: {}, sorting by: {}",id, sortBy);
        if (!availableSortEnvs.contains(sortBy)) {
            log.debug("sortBy parameter invalid: {}", sortBy);
            throw new AccessException("invalid parameter: " + sortBy);
        }
        Sort sort = Sort.by(sortBy);
       return repository.findByAuthorId(id, sort).orElseThrow(()-> new NoTaskException(id.toString()));
    }

    public void changeStatusById (Long taskId,TaskStatus status) {
       Task task = repository.findById(taskId).orElseThrow(()->new NoTaskException(taskId.toString()));
       task.setTaskStatus(status);
       repository.save(task);
       meterRegistry.counter("task.statuschange").increment();
       log.info("TaskId {} status changed: {}", task.getId(), task.getTaskStatus());
    }
    private Task getTaskByCreateDto(TaskCreateDto dto, Long authorID) {
        Task task = new Task();
        task.setAuthorId(authorID);
        task.setCreatedAt(Timestamp.valueOf(LocalDateTime.now(ZoneOffset.UTC)));
        task.setDeadline(dto.getDeadline());
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setTaskStatus(TaskStatus.NEW);
        return task;
    }


}
