package com.commercecore.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProductRequest(

        // 1. Product name
        @NotBlank(message = "Name is required")
        @NotNull
        @Size(max = 150,message = "Name maximum size is 150 characters")
        String name,

        // 2. Optional description
        String description,

        // 3. Unique SKU
        //    Required, max 100 characters
        @NotBlank(message = "SKU is required")
        @NotNull
        @Size(max = 100, message = "SKU maximum size is 100 characters")
        String sku,

        // 4. Price
        //    Required, positive, max 2 decimal places
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,

        // 5. Initial stock
        //    Required, zero or greater
        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity cannot be negative")
        Integer stockQuantity

) {}
