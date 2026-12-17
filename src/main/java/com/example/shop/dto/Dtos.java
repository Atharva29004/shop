package com.example.shop.dto;
import com.example.shop.entity.RoleName;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class Dtos {
    private Dtos() {}
    public record RegisterRequest(@NotBlank String name, @NotBlank @Email String email,
                                  @NotBlank @Size(min = 8, max = 64) String password) {}
    public record CreateUserRequest(@NotBlank String name, @NotBlank @Email String email,
                                    @NotBlank @Size(min = 8, max = 64) String password, @NotNull RoleName role) {}
    public record RoleRequest(@NotNull RoleName role) {}
    public record StatusRequest(@NotNull Boolean enabled) {}
    public record UserResponse(Long id, String name, String email, RoleName role, boolean enabled) {}
    public record CategoryRequest(@NotBlank String name) {}
    public record CategoryResponse(Long id, String name) {}
    public record ProductRequest(@NotBlank String name, @Size(max = 255) String description,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal price,
            @NotNull Long categoryId, @NotNull @Min(0) Integer quantity) {}
    public record ProductUpdateRequest(@NotBlank String name, @Size(max = 255) String description) {}
    public record PriceRequest(@NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal price) {}
    public record InventoryRequest(@NotNull @Min(0) Integer quantity) {}
    public record AssignCategoryRequest(@NotNull Long categoryId) {}
    public record ProductResponse(Long id, String name, String description, BigDecimal price,
                                  String category, boolean enabled, int stock) {}
    public record CartItemRequest(@NotNull Long productId, @NotNull @Min(1) @Max(1000) Integer quantity) {}
    public record QuantityRequest(@NotNull @Min(1) @Max(1000) Integer quantity) {}
    public record CartLine(Long itemId, Long productId, String name, BigDecimal unitPrice, int quantity, BigDecimal subtotal) {}
    public record CartResponse(List<CartLine> items, BigDecimal total) {}
    public record ValidationResponse(boolean valid, List<String> issues, BigDecimal total) {}
    public record AddressRequest(@NotBlank String line1, @NotBlank String city, @NotBlank String state,
                                 @NotBlank @Pattern(regexp = "\\d{6}", message = "must be 6 digits") String pincode) {}
    public record AddressResponse(Long id, String line1, String city, String state, String pincode) {}
    public record CheckoutRequest(@NotNull Long addressId, @NotBlank @Pattern(regexp = "COD|CARD|UPI") String paymentMethod) {}
    public record OrderLine(Long productId, String name, BigDecimal unitPrice, int quantity) {}
    public record OrderResponse(Long id, String customer, String status, BigDecimal total, String paymentReference,
                                String shippingAddress, Instant createdAt, List<OrderLine> items) {}
}
