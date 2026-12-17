package com.example.shop.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
@Entity @Getter @Setter @Table(name="addresses")
public class Address {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) private User user;
    @Column(nullable=false) private String line1;
    @Column(nullable=false) private String city;
    @Column(nullable=false) private String state;
    @Column(nullable=false) private String pincode;
}
