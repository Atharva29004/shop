package com.example.shop.repository;
import com.example.shop.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByEnabledTrue();
    List<Product> findByEnabledTrueAndCategoryId(Long categoryId);
    boolean existsByCategoryId(Long categoryId);
}
