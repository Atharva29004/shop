package com.example.shop.service;
import com.example.shop.dto.Dtos.*;
import com.example.shop.entity.*;
import com.example.shop.exception.*;
import com.example.shop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
@Service @RequiredArgsConstructor @Transactional
public class PaymentService {
    /** Mock gateway. A real one needs idempotency and must not be called while holding DB locks. */
    public String pay(String method, BigDecimal amount) {
        return method + "-" + UUID.randomUUID();
    }
}
