package com.example.shop.exception;
import org.springframework.http.HttpStatus;
import java.util.List;
public class InsufficientStockException extends ApiException {
    public InsufficientStockException(String message) { super(HttpStatus.CONFLICT, message, List.of()); }
}
