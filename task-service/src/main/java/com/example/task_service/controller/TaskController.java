package com.example.task_service.controller;

import com.example.task_service.dto.TaskCreateDto;
import com.example.task_service.model.Task;
import com.example.task_service.security.JwtAuthentication;
import com.example.task_service.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<List<Task>> getTasks(@RequestParam(defaultValue = "createdAt") String sortBy) {
        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        List<Task> tasks = taskService.getByAuthorIdSort(authentication.getUserId(), sortBy);
        return ResponseEntity.ok(tasks);
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<Task> getTask(@PathVariable("id") Long taskId) {
        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
       Task task = taskService.getByIdAndAuthorId(taskId,authentication.getUserId());
        return ResponseEntity.ok().body(task);
    }


    @PostMapping("/")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<String> createTask(@Valid @RequestBody TaskCreateDto dto) {
        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        Long userId = authentication.getUserId();
        taskService.createTaskByDto(dto, userId);
        return ResponseEntity.ok("created");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<String> deleteTaskByUser(@PathVariable("id") Long taskId){
        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        taskService.deleteByIdAndAuthorId(taskId,authentication.getUserId());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("deleted");
    }


    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<String> deleteTaskByAdmin(@PathVariable("id") Long taskId) {
        taskService.deleteById(taskId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("deleted");
    }


}
