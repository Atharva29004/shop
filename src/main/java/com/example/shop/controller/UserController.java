package com.example.shop.controller;
import com.example.shop.dto.Dtos.*;
import com.example.shop.entity.RoleName;
import com.example.shop.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;
@RestController @RequiredArgsConstructor @RequestMapping("/api")
public class UserController {
    private final CartService cart;
    private final AddressService addresses;
    private final OrderService orders;
    @GetMapping("/cart") public CartResponse cart(Principal p) { return cart.view(p.getName()); }
    @PostMapping("/cart/items") public CartResponse add(Principal p, @Valid @RequestBody CartItemRequest r) {
        return cart.add(p.getName(), r);
    }
    @PutMapping("/cart/items/{id}") public CartResponse update(Principal p, @PathVariable Long id, @Valid @RequestBody QuantityRequest r) {
        return cart.update(p.getName(), id, r.quantity());
    }
    @DeleteMapping("/cart/items/{id}") public CartResponse remove(Principal p, @PathVariable Long id) {
        return cart.remove(p.getName(), id);
    }
    @GetMapping("/cart/validate") public ValidationResponse validate(Principal p) { return cart.validate(p.getName()); }
    @PostMapping("/addresses") @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse addAddress(Principal p, @Valid @RequestBody AddressRequest r) { return addresses.add(p.getName(), r); }
    @GetMapping("/addresses") public List<AddressResponse> addresses(Principal p) { return addresses.list(p.getName()); }
    @PostMapping("/orders/checkout") @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(Principal p, @Valid @RequestBody CheckoutRequest r) { return orders.checkout(p.getName(), r); }
    @GetMapping("/orders") public List<OrderResponse> orders(Principal p) { return orders.mine(p.getName()); }
}
