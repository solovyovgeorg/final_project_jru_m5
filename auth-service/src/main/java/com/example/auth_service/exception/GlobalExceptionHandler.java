package com.example.auth_service.exception;

import com.example.auth_service.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ErrorResponse> handleAuthEx(AuthException ex) {
        log.info("Auth exception: {}" ,ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(ex.getMessage()));
    }
    @ExceptionHandler(UserAlreadyExistEx.class)
    public ResponseEntity<ErrorResponse> handleUserServiceNFEex(UserAlreadyExistEx ex) {
        log.info("User already exist exception: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(ex.getMessage()));
    }
    @ExceptionHandler(UserNotFoundEx.class)
    public ResponseEntity<ErrorResponse> handleUserServiceNFEex(UserNotFoundEx ex) {
        log.info("User not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(ex.getMessage()));
    }
    @ExceptionHandler(UserServiceException.class)
    public ResponseEntity<ErrorResponse> handleUserServiceNFEex(UserServiceException ex) {
        log.info("User service exception: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(ex.getMessage()));
    }
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleOtherRuntimeEx(AppException ex) {
        log.error("App exception: ", ex);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ErrorResponse("unknown error"));
    }
}
