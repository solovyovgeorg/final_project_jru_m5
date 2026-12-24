package com.example.task_service.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    private final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(AccessException.class)
    public ResponseEntity<String> handleAccessException(AccessException ex) {
        log.info("Access exception: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
    }
    @ExceptionHandler(NoTaskException.class)
    public ResponseEntity<String> handleNoTaskException(NoTaskException ex) {
        log.info("Not found task: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found");
    }

}
