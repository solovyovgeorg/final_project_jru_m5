package com.example.deadliner.service;

import com.example.deadliner.model.IdempotencyEntity;
import com.example.deadliner.repository.IdempotencyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class IdempotencyService {
    private IdempotencyRepository repository;

    public IdempotencyService(IdempotencyRepository repository) {
        this.repository = repository;
    }

    public boolean save(IdempotencyEntity entity) {
        try {
            repository.saveAndFlush(entity);
            return true;
        } catch (DataIntegrityViolationException e) {
            return false;
        }
    }
}
