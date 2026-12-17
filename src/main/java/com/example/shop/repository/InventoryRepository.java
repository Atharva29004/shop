package com.example.shop.repository;
import com.example.shop.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductId(Long productId);

    /** Atomic check-and-decrement: returns 0 if stock is insufficient, so stock can never oversell. */
    @Modifying
    @Query("update Inventory i set i.quantity = i.quantity - :qty where i.product.id = :productId and i.quantity >= :qty")
    int reduceStock(@Param("productId") Long productId, @Param("qty") int qty);
}
