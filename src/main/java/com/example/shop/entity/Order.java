package com.example.shop.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
@Entity @Getter @Setter @Table(name="orders")
public class Order {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) private User user;
    @Column(nullable=false, length=1000) private String shippingAddress;
    @Column(nullable=false, precision=14, scale=2) private BigDecimal total;
    @Column(nullable=false) private String status;
    @Column(nullable=false) private String paymentReference;
    @Column(nullable=false) private Instant createdAt = Instant.now();
    @OneToMany(mappedBy="order", cascade=CascadeType.ALL) private List<OrderItem> items = new ArrayList<>();
}
