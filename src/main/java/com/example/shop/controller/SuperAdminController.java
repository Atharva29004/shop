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
@RestController @RequiredArgsConstructor @RequestMapping("/api/super")
public class SuperAdminController {
    private final UserService users;
    private final CatalogService catalog;
    private final OrderService orders;
    @GetMapping("/roles") public RoleName[] roles() { return RoleName.values(); }
    @GetMapping("/users") public List<UserResponse> users() { return users.list(); }
    @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest r) { return users.create(r); }
    @PatchMapping("/users/{id}/role") public UserResponse role(@PathVariable Long id, @Valid @RequestBody RoleRequest r, Principal p) {
        return users.changeRole(id, r.role(), p.getName());
    }
    @PatchMapping("/users/{id}/status") public UserResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest r, Principal p) {
        return users.setEnabled(id, r.enabled(), p.getName());
    }
    @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse addCategory(@Valid @RequestBody CategoryRequest r) { return catalog.saveCategory(null, r); }
    @PutMapping("/categories/{id}") public CategoryResponse editCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest r) {
        return catalog.saveCategory(id, r);
    }
    @DeleteMapping("/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) { catalog.deleteCategory(id); }
    @GetMapping("/orders") public List<OrderResponse> allOrders() { return orders.all(); }
}
