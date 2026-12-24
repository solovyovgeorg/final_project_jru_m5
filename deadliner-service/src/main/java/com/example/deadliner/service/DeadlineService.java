package com.example.deadliner.service;

import com.example.deadliner.enums.TaskStatus;
import com.example.deadliner.model.DeadlineEntity;
import com.example.deadliner.repository.DeadlineEntityRepositiory;
import org.springframework.stereotype.Service;

@Service
public class DeadlineService {
    private DeadlineEntityRepositiory repositiory;

    public DeadlineService(DeadlineEntityRepositiory repositiory) {
        this.repositiory = repositiory;
    }

    public void save(DeadlineEntity deadlineEntity) {
        repositiory.save(deadlineEntity);
    }
    public void changeStatus(Long id, TaskStatus status) {
       DeadlineEntity deadlineEntity = repositiory.findById(id).orElseThrow(()-> new RuntimeException());
        deadlineEntity.setTaskStatus(status);
        repositiory.save(deadlineEntity);
    }
}
