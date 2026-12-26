package com.commercecore.product.service;


import com.commercecore.product.dto.CreateProductRequest;
import com.commercecore.product.dto.ProductResponse;
import com.commercecore.product.entity.ProductEntity;
import com.commercecore.product.enums.ProductStatus;
import com.commercecore.product.exception.DuplicateSkuException;
import com.commercecore.product.mapper.ProductMapper;
import com.commercecore.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void shouldCreateProductSuccessfully() {

        // Arrange

        // 1. Create a valid CreateProductRequest
        //    name = "  Gaming Laptop  "
        //    sku = " laptop-001 "
        //    description = null
        //    price = 1299.99
        //    stockQuantity = 10
        CreateProductRequest createProductRequest = new CreateProductRequest(
                "   Gaming Laptop   ",
                null,
                " laptop-001  ",
                BigDecimal.valueOf(1299.99),
                10
        );

        // 2. Create a ProductEntity to be returned
        //    by productMapper.toEntity(request)
        ProductEntity newProduct = new ProductEntity();

        ProductResponse expectedResponse  = new ProductResponse(
                UUID.randomUUID(),
                "Gaming Laptop",
                null,
                "LAPTOP-001",
                new BigDecimal("1299.99"),
                "EUR",
                10,
                ProductStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
                );

        // 3. Mock productRepository.existsBySku("LAPTOP-001")
        //    to return false
        when(productRepository.existsBySku("LAPTOP-001"))
                .thenReturn(false);

        // 4. Mock productMapper.toEntity(request)
        //    to return the prepared ProductEntity
        when(productMapper.toEntity(createProductRequest))
                .thenReturn(newProduct);

        // 5. Mock productRepository.saveAndFlush(...)
        //    to return its ProductEntity argument
        when(productRepository.saveAndFlush(newProduct))
                .thenReturn(newProduct);

        // 6. Mock productMapper.toResponse(...)
        //    to return a ProductResponse
        when(productMapper.toResponse(newProduct))
                .thenReturn(expectedResponse);
        // Act

        // 7. Call productService.createProduct(request)
        ProductResponse result = productService.createProduct(createProductRequest);
        // Assert

        // 8. Verify response fields
        assertThat(result.name()).isEqualTo("Gaming Laptop");
        assertThat(result.sku()).isEqualTo("LAPTOP-001");
        assertThat(result.price()).isEqualTo(new BigDecimal("1299.99"));
        assertThat(result.currency()).isEqualTo("EUR");
        assertThat(result.status()).isEqualTo(ProductStatus.ACTIVE);

        // 9. Capture the entity passed to saveAndFlush()
        ArgumentCaptor<ProductEntity> captor =
                ArgumentCaptor.forClass(ProductEntity.class);

        // 10. Verify saveAndFlush() was called once
        verify(productRepository, times(1))
                .saveAndFlush(captor.capture());
    }


    @Test
    void shouldRejectDuplicateSku() {

        // Arrange

        // 1. Create a valid CreateProductRequest
        //    SKU = " laptop-001 "
        CreateProductRequest createProductRequest = new CreateProductRequest(
                "Gaming Laptop",
                null,
                "  laptop-001  ",
                BigDecimal.valueOf(1299.99),
                10
        );

        // 2. Mock existsBySku("LAPTOP-001")
        //    to return true
        when(productRepository.existsBySku("LAPTOP-001"))
                .thenReturn(Boolean.TRUE);

        // Act & Assert

        // 3. Call productService.createProduct(request)
        //    inside assertThatThrownBy(...)
        assertThatThrownBy(() ->
                productService.createProduct(createProductRequest))
                .isInstanceOf(DuplicateSkuException.class);

        // 5. Verify the repository checked the
        //    normalized SKU
        verify(productRepository, times(1)).existsBySku("LAPTOP-001");

        // 6. Verify saveAndFlush() was never called
        verify(productRepository, times(0)).saveAndFlush(any());
        // 7. Verify productMapper.toEntity()
        //    was never called
        verify(productMapper, times(0)).toResponse(any());
    }



}

