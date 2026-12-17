package com.example.shop.exception;
import org.springframework.http.HttpStatus;
import java.util.List;
public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String message) { super(HttpStatus.NOT_FOUND, message, List.of()); }
}
