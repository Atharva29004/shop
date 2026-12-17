package com.example.shop.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
@Entity @Getter @Setter @Table(name="cart")
public class Cart {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="user_id", unique=true) private User user;
    @OneToMany(mappedBy="cart", cascade=CascadeType.ALL, orphanRemoval=true) private List<CartItem> items = new ArrayList<>();
}
