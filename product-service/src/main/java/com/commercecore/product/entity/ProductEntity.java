package com.commercecore.product.entity;

import com.commercecore.product.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
@Setter
public class ProductEntity {

    // 1. Primary key
    // UUID id
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    // 2. Basic product information
    @Column(name = "name", nullable = false, length = 150)
    private String  name;

    @Column(columnDefinition = "TEXT")
    String  description;

    @Column(nullable = false, unique = true, length = 100)
    String  sku;

    // 3. Pricing
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    String currency = "EUR";

    // 4. Inventory
    @Column(nullable = false)
    private Integer stockQuantity = 0;

    // 5. Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    ProductStatus status = ProductStatus.ACTIVE;

    // 6. Timestamps
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    LocalDateTime updatedAt;

}



