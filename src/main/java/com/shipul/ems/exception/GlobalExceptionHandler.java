package com.shipul.ems.exception;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<?> notFound(ResourceNotFoundException e) { return response(HttpStatus.NOT_FOUND,e.getMessage()); }
    @ExceptionHandler(ConflictException.class)
    ResponseEntity<?> conflict(ConflictException e) { return response(HttpStatus.CONFLICT,e.getMessage()); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> integrity() { return response(HttpStatus.CONFLICT,"The record conflicts with existing data."); }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<?> auth() { return response(HttpStatus.UNAUTHORIZED,"Invalid email or password."); }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<?> malformed() { return response(HttpStatus.BAD_REQUEST,"Invalid request body."); }
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<?> invalid(IllegalArgumentException e) { return response(HttpStatus.BAD_REQUEST,e.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validation(MethodArgumentNotValidException e) {
        Map<String,String> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(err -> fields.putIfAbsent(err.getField(),err.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("message","Please correct the highlighted fields.","fields",fields));
    }
    private ResponseEntity<?> response(HttpStatus status,String message) {
        return ResponseEntity.status(status).body(Map.of("message",message));
    }
}
