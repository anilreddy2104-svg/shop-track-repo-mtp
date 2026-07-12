package com.shoptrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product entity — maps to the 'products' table in MariaDB on VM3.
 *
 * Fields:
 *   sku        — unique product code (e.g. SKU001)
 *   name       — display name
 *   category   — product category (Electronics, Stationery, etc.)
 *   unitPrice  — selling price before GST
 *   quantity   — current stock level (triggers alert when below threshold)
 *   gstRate    — GST percentage (e.g. 18.00 for 18%)
 *   createdAt  — auto-set on insert
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    @NotBlank(message = "SKU is required")
    private String sku;

    @Column(nullable = false, length = 200)
    @NotBlank(message = "Product name is required")
    private String name;

    @Column(length = 100)
    private String category;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal unitPrice;

    @Column(nullable = false)
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;

    @Column(nullable = false, precision = 5, scale = 2)
    @NotNull(message = "GST rate is required")
    private BigDecimal gstRate = BigDecimal.valueOf(18.00);

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
