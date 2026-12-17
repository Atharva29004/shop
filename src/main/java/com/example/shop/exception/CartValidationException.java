package com.example.shop.exception;
import org.springframework.http.HttpStatus;
import java.util.List;
public class CartValidationException extends ApiException {
    public CartValidationException(List<String> issues) { super(HttpStatus.CONFLICT, "Cart validation failed", issues); }
}
