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
public class OrderService {
    private final OrderRepository orders;
    private final AddressRepository addresses;
    private final InventoryRepository inventory;
    private final CartService carts;
    private final PaymentService payments;
    private final UserService users;

    /** One transaction: any failure rolls back stock, order and cart together. */
    public OrderResponse checkout(String email, CheckoutRequest r) {
        Cart cart = carts.cart(email);
        Address a = addresses.findByIdAndUserId(r.addressId(), cart.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        List<String> issues = carts.issues(cart);
        if (!issues.isEmpty()) throw new CartValidationException(issues);

        Order order = new Order();
        order.setUser(cart.getUser());
        order.setShippingAddress(String.join(", ", a.getLine1(), a.getCity(), a.getState(), a.getPincode()));
        BigDecimal total = BigDecimal.ZERO;
        // Fixed product order avoids deadlocks between concurrent checkouts.
        var sorted = cart.getItems().stream().sorted(Comparator.comparing((CartItem i) -> i.getProduct().getId())).toList();
        for (CartItem i : sorted) {
            Product p = i.getProduct();
            if (inventory.reduceStock(p.getId(), i.getQuantity()) == 0)
                throw new InsufficientStockException("Insufficient stock for " + p.getName());
            OrderItem line = new OrderItem();
            line.setOrder(order);
            line.setProductId(p.getId());
            line.setProductName(p.getName());
            line.setUnitPrice(p.getPrice());
            line.setQuantity(i.getQuantity());
            order.getItems().add(line);
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
        }
        order.setTotal(total);
        order.setPaymentReference(payments.pay(r.paymentMethod(), total));
        order.setStatus(r.paymentMethod().equals("COD") ? "PLACED" : "PAID");
        orders.save(order);
        cart.getItems().clear();
        return dto(order);
    }
    @Transactional(readOnly = true)
    public List<OrderResponse> mine(String email) {
        return orders.findByUserIdOrderByIdDesc(users.current(email).getId()).stream().map(this::dto).toList();
    }
    @Transactional(readOnly = true)
    public List<OrderResponse> all() { return orders.findAll().stream().map(this::dto).toList(); }

    private OrderResponse dto(Order o) {
        return new OrderResponse(o.getId(), o.getUser().getEmail(), o.getStatus(), o.getTotal(), o.getPaymentReference(),
                o.getShippingAddress(), o.getCreatedAt(), o.getItems().stream()
                .map(i -> new OrderLine(i.getProductId(), i.getProductName(), i.getUnitPrice(), i.getQuantity())).toList());
    }
}
