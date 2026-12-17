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
public class CatalogService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final InventoryRepository inventory;

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories() {
        return categories.findAll().stream().map(c -> new CategoryResponse(c.getId(), c.getName())).toList();
    }
    public CategoryResponse saveCategory(Long id, CategoryRequest r) {
        Category c = id == null ? new Category() : category(id);
        if (!r.name().equalsIgnoreCase(c.getName()) && categories.existsByNameIgnoreCase(r.name()))
            throw new ConflictException("Category already exists");
        c.setName(r.name());
        categories.save(c);
        return new CategoryResponse(c.getId(), c.getName());
    }
    public void deleteCategory(Long id) {
        if (products.existsByCategoryId(id)) throw new ConflictException("Category has products");
        categories.delete(category(id));
    }
    /** Public view: enabled products only. */
    @Transactional(readOnly = true)
    public List<ProductResponse> browse(Long categoryId) {
        var list = categoryId == null ? products.findByEnabledTrue() : products.findByEnabledTrueAndCategoryId(categoryId);
        return list.stream().map(this::dto).toList();
    }
    @Transactional(readOnly = true)
    public List<ProductResponse> all() { return products.findAll().stream().map(this::dto).toList(); }

    public ProductResponse create(ProductRequest r) {
        Product p = new Product();
        p.setName(r.name());
        p.setDescription(r.description());
        p.setPrice(r.price());
        p.setCategory(category(r.categoryId()));
        products.save(p);
        Inventory i = new Inventory();
        i.setProduct(p);
        i.setQuantity(r.quantity());
        inventory.save(i);
        return dto(p);
    }
    public ProductResponse update(Long id, ProductUpdateRequest r) {
        Product p = product(id);
        p.setName(r.name());
        p.setDescription(r.description());
        return dto(p);
    }
    public ProductResponse price(Long id, BigDecimal price) {
        Product p = product(id);
        p.setPrice(price);
        return dto(p);
    }
    public ProductResponse stock(Long id, int quantity) {
        Product p = product(id);
        stockRow(id).setQuantity(quantity);
        return dto(p);
    }
    public ProductResponse enable(Long id, boolean enabled) {
        Product p = product(id);
        p.setEnabled(enabled);
        return dto(p);
    }
    public ProductResponse assign(Long id, Long categoryId) {
        Product p = product(id);
        p.setCategory(category(categoryId));
        return dto(p);
    }
    Product product(Long id) {
        return products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
    }
    private Category category(Long id) {
        return categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category " + id + " not found"));
    }
    private Inventory stockRow(Long productId) {
        return inventory.findByProductId(productId).orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
    }
    private ProductResponse dto(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getCategory().getName(), p.isEnabled(), stockRow(p.getId()).getQuantity());
    }
}
