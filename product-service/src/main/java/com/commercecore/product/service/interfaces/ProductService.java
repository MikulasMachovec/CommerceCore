package com.commercecore.product.service.interfaces;

import com.commercecore.product.dto.CreateProductRequest;
import com.commercecore.product.dto.PagedProductResponse;
import com.commercecore.product.dto.ProductResponse;

import java.util.UUID;

public interface ProductService {

    // Create a product from the request
    // Return the created product as a response DTO
    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse getProductById(UUID productId);
    PagedProductResponse getActiveProducts(int page, int size);
}
