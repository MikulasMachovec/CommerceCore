package com.commercecore.product.controller;

import com.commercecore.product.dto.CreateProductRequest;
import com.commercecore.product.dto.ProductResponse;
import com.commercecore.product.service.interfaces.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request
    ) {

        // 1. Call productService.createProduct(request)
        ProductResponse productResponse = productService.createProduct(request);

        // 2. Obtain the created ProductResponse

        // 3. Return HTTP 201 Created
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productResponse);
        // 4. Include the created product in the response body
    }
}
