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
@RestController @RequiredArgsConstructor @RequestMapping("/api/admin/products")
public class AdminController {
    private final CatalogService catalog;
    @GetMapping public List<ProductResponse> all() { return catalog.all(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest r) { return catalog.create(r); }
    @PutMapping("/{id}") public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductUpdateRequest r) {
        return catalog.update(id, r);
    }
    @PatchMapping("/{id}/price") public ProductResponse price(@PathVariable Long id, @Valid @RequestBody PriceRequest r) {
        return catalog.price(id, r.price());
    }
    @PatchMapping("/{id}/inventory") public ProductResponse stock(@PathVariable Long id, @Valid @RequestBody InventoryRequest r) {
        return catalog.stock(id, r.quantity());
    }
    @PatchMapping("/{id}/status") public ProductResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        return catalog.enable(id, r.enabled());
    }
    @PatchMapping("/{id}/category") public ProductResponse category(@PathVariable Long id, @Valid @RequestBody AssignCategoryRequest r) {
        return catalog.assign(id, r.categoryId());
    }
}
