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
public class PublicController {
    private final CatalogService catalog;
    private final UserService users;
    @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest r) {
        return users.create(new CreateUserRequest(r.name(), r.email(), r.password(), RoleName.USER));
    }
    @GetMapping("/categories") public List<CategoryResponse> categories() { return catalog.categories(); }
    @GetMapping("/products") public List<ProductResponse> products(@RequestParam(required = false) Long categoryId) {
        return catalog.browse(categoryId);
    }
}
