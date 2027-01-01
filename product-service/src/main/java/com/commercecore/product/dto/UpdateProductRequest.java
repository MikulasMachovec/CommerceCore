package com.commercecore.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateProductRequest(

        // name:
        // @NotBlank
        // @Size(max = 150)
        @NotBlank
        @Size(max = 150)
        String name,

        // description:
        // optional
        String description,

        // sku:
        // @NotBlank
        // @Size(max = 100)
        @NotBlank
        @Size(max = 100)
        String sku,

        // price:
        // @NotNull
        // @Positive
        // @Digits(integer = 10, fraction = 2)
        @NotNull
        @Positive
        @Digits(integer = 10, fraction = 2)
        BigDecimal price
) {
}
