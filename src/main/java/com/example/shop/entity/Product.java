package com.example.shop.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
@Entity @Getter @Setter @Table(name="products")
public class Product {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    private String description;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal price;
    private boolean enabled = true;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) private Category category;
}
