package com.example.task_service.exception;

import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AccessException.class)
    public ResponseEntity<String> handleAccessException(AccessException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
    }
    @ExceptionHandler(NoTaskException.class)
    public ResponseEntity<String> handleNoTaskException(NoTaskException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found");
    }

}
