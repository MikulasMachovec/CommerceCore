package com.commercecore.product.dto;

import com.commercecore.product.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(

        // 1. Product identifier
        UUID id,

        // 2. Product information
        String name,
        String description,
        String sku,

        // 3. Pricing
        BigDecimal price,
        String currency,

        // 4. Inventory
        Integer stockQuantity,

        // 5. Status
        ProductStatus status,

        // 6. Timestamps
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}

