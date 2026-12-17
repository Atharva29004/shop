package com.example.shop.exception;
import org.springframework.http.HttpStatus;
import java.util.List;
public class ConflictException extends ApiException {
    public ConflictException(String message) { super(HttpStatus.CONFLICT, message, List.of()); }
}
