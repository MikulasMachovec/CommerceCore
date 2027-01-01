package com.commercecore.product.service.interfaces;

import com.commercecore.product.dto.CreateProductRequest;
import com.commercecore.product.dto.PagedProductResponse;
import com.commercecore.product.dto.ProductResponse;
import com.commercecore.product.dto.UpdateProductRequest;

import java.util.UUID;

public interface ProductService {

    // Create a product from the request
    // Return the created product as a response DTO
    ProductResponse createProduct(CreateProductRequest request);

    // Update product
    ProductResponse updateProduct(UUID productId,UpdateProductRequest request);


    ProductResponse getProductById(UUID productId);
    PagedProductResponse getActiveProducts(int page, int size);
}
