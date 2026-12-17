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
public class CartService {
    private final CartRepository carts;
    private final InventoryRepository inventory;
    private final CatalogService catalog;
    private final UserService users;

    public CartResponse view(String email) { return dto(cart(email)); }

    /** Adds to any quantity already in the cart. */
    public CartResponse add(String email, CartItemRequest r) {
        Cart cart = cart(email);
        Product product = catalog.product(r.productId());
        CartItem item = cart.getItems().stream().filter(i -> i.getProduct().getId().equals(r.productId()))
                .findFirst().orElse(null);
        int quantity = r.quantity() + (item == null ? 0 : item.getQuantity());
        check(product, quantity);
        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            cart.getItems().add(item);
        }
        item.setQuantity(quantity);
        carts.flush();
        return dto(cart);
    }
    public CartResponse update(String email, Long itemId, int quantity) {
        Cart cart = cart(email);
        CartItem item = item(cart, itemId);
        check(item.getProduct(), quantity);
        item.setQuantity(quantity);
        return dto(cart);
    }
    public CartResponse remove(String email, Long itemId) {
        Cart cart = cart(email);
        cart.getItems().remove(item(cart, itemId));
        return dto(cart);
    }
    public ValidationResponse validate(String email) {
        Cart cart = cart(email);
        List<String> issues = issues(cart);
        return new ValidationResponse(issues.isEmpty(), issues, dto(cart).total());
    }
    /** Shared by the validate endpoint and checkout. */
    List<String> issues(Cart cart) {
        if (cart.getItems().isEmpty()) return List.of("Cart is empty");
        List<String> issues = new ArrayList<>();
        for (CartItem i : cart.getItems()) {
            Product p = i.getProduct();
            int stock = stock(p);
            if (!p.isEnabled()) issues.add(p.getName() + " is no longer available");
            else if (i.getQuantity() > stock) issues.add(p.getName() + ": requested " + i.getQuantity() + ", available " + stock);
        }
        return issues;
    }
    /** Returns the user's cart, locked until the transaction ends. */
    Cart cart(String email) {
        User user = users.current(email);
        return carts.lockByUserId(user.getId()).orElseGet(() -> {
            Cart c = new Cart();
            c.setUser(user);
            return carts.save(c);
        });
    }
    private void check(Product p, int quantity) {
        if (!p.isEnabled()) throw new ConflictException("Product is not available");
        if (quantity > stock(p)) throw new InsufficientStockException("Only " + stock(p) + " of " + p.getName() + " available");
    }
    private int stock(Product p) {
        return inventory.findByProductId(p.getId()).map(Inventory::getQuantity).orElse(0);
    }
    private CartItem item(Cart cart, Long id) {
        return cart.getItems().stream().filter(i -> i.getId().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
    }
    CartResponse dto(Cart cart) {
        var lines = cart.getItems().stream().map(i -> {
            Product p = i.getProduct();
            return new CartLine(i.getId(), p.getId(), p.getName(), p.getPrice(), i.getQuantity(),
                    p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
        }).toList();
        return new CartResponse(lines, lines.stream().map(CartLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
