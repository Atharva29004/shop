package com.example.shop.exception;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    public record ApiError(Instant timestamp, int status, String message, List<String> details) {}

    private ResponseEntity<Object> error(HttpStatusCode status, String message, List<String> details) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(), message, details));
    }
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Object> api(ApiException e) { return error(e.getStatus(), e.getMessage(), e.getDetails()); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> integrity(DataIntegrityViolationException e) {
        return error(HttpStatus.CONFLICT, "Duplicate or referenced data", List.of());
    }
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return error(status, "Validation failed", e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage()).toList());
    }
}
