package com.example.shop.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
@Entity @Getter @Setter @Table(name="cart_items", uniqueConstraints=@UniqueConstraint(columnNames={"cart_id","product_id"}))
public class CartItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) private Cart cart;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) private Product product;
    private int quantity;
}
