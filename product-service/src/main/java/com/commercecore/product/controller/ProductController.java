package com.commercecore.product.controller;

import com.commercecore.product.dto.CreateProductRequest;
import com.commercecore.product.dto.PagedProductResponse;
import com.commercecore.product.dto.ProductResponse;
import com.commercecore.product.dto.UpdateProductRequest;
import com.commercecore.product.service.interfaces.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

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
        // Obtain the created ProductResponse
        ProductResponse productResponse = productService.createProduct(request);

        // 3. Return HTTP 201 Created
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productResponse);
        // 4. Include the created product in the response body
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(
            @PathVariable UUID id
    ){
        ProductResponse productResponse = productService.getProductById(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(productResponse);
    }

    @GetMapping
    public ResponseEntity<PagedProductResponse> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
            ) {
        PagedProductResponse productResponse = productService.getActiveProducts(page, size);
        return ResponseEntity.ok(productResponse);
    };

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequest request
    ) {

        // 1. Call productService.updateProduct(id, request)
        ProductResponse response = productService.updateProduct(id, request);
        // 2. Return 200 OK with updated ProductResponse
        return ResponseEntity.ok(response);
    }
}
