package com.commercecore.product.service;


import com.commercecore.product.dto.CreateProductRequest;
import com.commercecore.product.dto.PagedProductResponse;
import com.commercecore.product.dto.ProductResponse;
import com.commercecore.product.dto.UpdateProductRequest;
import com.commercecore.product.entity.ProductEntity;
import com.commercecore.product.enums.ProductStatus;
import com.commercecore.product.exception.DuplicateSkuException;
import com.commercecore.product.exception.ProductNotFoundException;
import com.commercecore.product.mapper.ProductMapper;
import com.commercecore.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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

    @Test
    void shouldReturnActiveProductById() {

        // Arrange

        // 1. Generate a UUID for the product
        UUID productId = UUID.randomUUID();
        // 2. Create ProductEntity
        //    - Set ID to generated UUID
        //    - Set status to ACTIVE
        //    - Set name, SKU, price, currency, stock
        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setStatus(ProductStatus.ACTIVE);
        product.setName("Test Laptop");
        product.setSku("laptop-001");
        product.setPrice(BigDecimal.valueOf(1399.99));
        product.setCurrency("EUR");
        product.setStockQuantity(1);

        // 3. Create expected ProductResponse
        //    containing the same product information
        ProductResponse expectedResponse  = new ProductResponse(
                productId,
                "Test Laptop",
                null,
                "LAPTOP-001",
                BigDecimal.valueOf(1399.99),
                "EUR",
                1,ProductStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        // 4. Mock productRepository.findById(productId)
        //    to return Optional.of(product)
        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        // 5. Mock productMapper.toResponse(product)
        //    to return expectedResponse
        when(productMapper.toResponse(product))
                .thenReturn(expectedResponse);
        // Act

        // 6. Call productService.getProductById(productId)
        ProductResponse result = productService.getProductById(productId);
        // Assert

        // 7. Verify returned ProductResponse matches expectedResponse
        assertThat(result).isEqualTo(expectedResponse);

        // 8. Verify repository.findById(productId) was called
        verify(productRepository, times(1)).findById(productId);
        // 9. Verify productMapper.toResponse(product) was called
        verify(productMapper, times(1)).toResponse(product);
    }

    @Test
    void shouldThrowWhenProductDoesNotExist() {

        // Arrange

        // 1. Generate a random UUID
        UUID productId = UUID.randomUUID();
        // 2. Mock findById(productId)
        //    to return Optional.empty()
        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());
        // Act & Assert

        // 3. Call getProductById(productId)
        //    inside assertThatThrownBy(...)
        assertThatThrownBy(() ->
                productService.getProductById(productId))
                .isInstanceOf(ProductNotFoundException.class);
        // 4. Verify ProductNotFoundException is thrown
        verify(productRepository, times(1)).findById(productId);
        // 5. Verify productMapper.toResponse(...)
        //    was never called
        verify(productMapper, never()).toResponse(any());
    }

    @Test
    void shouldThrowWhenProductIsInactive() {

        // Arrange

        // 1. Generate product UUID
        UUID productId = UUID.randomUUID();
        // 2. Create ProductEntity with status INACTIVE
        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setStatus(ProductStatus.INACTIVE);
        product.setName("Inactive Laptop");
        product.setSku("laptop-001");
        product.setPrice(BigDecimal.valueOf(1000.00));
        product.setCurrency("EUR");
        product.setStockQuantity(1);

        // 3. Mock repository.findById(productId)
        //    to return Optional.of(product)
        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        // Act & Assert

        // 4. Call getProductById(productId)
        assertThatThrownBy(() ->
                productService.getProductById(productId))
                .isInstanceOf(ProductNotFoundException.class);
        // 5. Verify ProductNotFoundException is thrown
        verify(productRepository, times(1)).findById(productId);
        // 6. Verify mapper was never called
        verifyNoInteractions(productMapper);
    }

    @Test
    void shouldReturnPaginatedActiveProducts() {

        // Arrange

        // 1. Create two ACTIVE ProductEntity objects
        UUID firstProductId = UUID.randomUUID();

        ProductEntity firstProduct = new ProductEntity();
        firstProduct.setId(firstProductId);
        firstProduct.setStatus(ProductStatus.ACTIVE);
        firstProduct.setName("Active Laptop");
        firstProduct.setSku("LAPTOP-001");
        firstProduct.setPrice(BigDecimal.valueOf(1000.00));
        firstProduct.setCurrency("EUR");
        firstProduct.setStockQuantity(1);

        UUID secondProductId = UUID.randomUUID();
        ProductEntity secondProduct = new ProductEntity();
        secondProduct.setId(secondProductId);
        secondProduct.setStatus(ProductStatus.ACTIVE);
        secondProduct.setName("Active Mouse");
        secondProduct.setSku("MOUSE-001");
        secondProduct.setPrice(BigDecimal.valueOf(100.00));
        secondProduct.setCurrency("EUR");
        secondProduct.setStockQuantity(1);
        // 2. Create matching ProductResponse objects

        ProductResponse firstExpectedResponse  = new ProductResponse(
                firstProductId,
                "Active Laptop",
                null,
                "LAPTOP-001",
                new BigDecimal("1000.00"),
                "EUR",
                1,
                ProductStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        ProductResponse secondExpectedResponse  = new ProductResponse(
                secondProductId,
                "Active Mouse",
                null,
                "MOUSE-001",
                new BigDecimal("100.00"),
                "EUR",
                1,
                ProductStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        // 3. Create Pageable:
        //    PageRequest.of(0, 10, Sort.by("name").ascending())
        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by("name").ascending());

        // 4. Create Page<ProductEntity>:
        //    new PageImpl<>(List.of(product1, product2),
        //                   pageable, 2)
        Page<ProductEntity> productPage = new PageImpl<>(List.of(firstProduct, secondProduct), pageable, 2);

        // 5. Mock repository.findAllByStatus(ACTIVE, pageable)
        //    to return the Page<ProductEntity>
        when(productRepository.findAllByStatus(ProductStatus.ACTIVE, pageable))
                .thenReturn(productPage);

        // 6. Mock mapper.toResponse(...) for both products
        when(productMapper.toResponse(firstProduct)).thenReturn(firstExpectedResponse);
        when(productMapper.toResponse(secondProduct)).thenReturn(secondExpectedResponse);
        // Act

        // 7. Call productService.getActiveProducts(0, 10)
        PagedProductResponse result = productService.getActiveProducts(0, 10);
        // Assert

        // 8. Verify content contains both expected responses
        assertThat(result.content())
                .containsExactly(firstExpectedResponse, secondExpectedResponse);
        // 9. Verify:
        //    page = 0
        //    size = 10
        //    totalElements = 2
        //    totalPages = 1
        assertThat(result.page()).isEqualTo(0);
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.totalPages()).isEqualTo(1);

        // 10. Verify repository was called with ACTIVE status

        verify(productRepository)
                .findAllByStatus(ProductStatus.ACTIVE, pageable);

        verify(productMapper).toResponse(firstProduct);
        verify(productMapper).toResponse(secondProduct);
    }

    @Test
    void shouldRejectNegativePage() {

        // 1. Call getActiveProducts(-1, 10)
        // 2. Assert InvalidPaginationException is thrown
        assertThatThrownBy(() ->
                productService.getActiveProducts(-1, 10))
                .isInstanceOf(IllegalArgumentException.class);
        // 3. Verify no interactions with repository or mapper
        verifyNoInteractions(productRepository);
        verify(productMapper, never()).toResponse(any());
    }

    @Test
    void shouldRejectInvalidPageSize() {

        // 1. Test size = 0
        // 2. Test size = 101
        // 3. Assert InvalidPaginationException for both
        assertThatThrownBy(() ->
                productService.getActiveProducts(0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Size must be between 1 and 100");

        assertThatThrownBy(() ->
                productService.getActiveProducts(0, 101))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Size must be between 1 and 100");;
        // 4. Verify no interactions with repository or mapper
        verifyNoInteractions(productRepository);
        verify(productMapper, never()).toResponse(any());
    }

    @Test
    void shouldUpdateProductSuccessfully() {

        // Arrange

        // 1. Generate a UUID for the existing product
        UUID productId = UUID.randomUUID();
        // 2. Create ProductEntity with:
        //    name = "Old Laptop"
        //    sku = "LAPTOP-001"
        //    price = 1000.00
        //    description = "Old description"
        //    stockQuantity = 15
        //    status = ACTIVE
        ProductEntity existingProduct = new ProductEntity();
        existingProduct.setId(productId);
        existingProduct.setStatus(ProductStatus.ACTIVE);
        existingProduct.setName("Old Laptop");
        existingProduct.setDescription("Old description");
        existingProduct.setSku("LAPTOP-001");
        existingProduct.setPrice(BigDecimal.valueOf(1000.00));
        existingProduct.setCurrency("EUR");
        existingProduct.setStockQuantity(15);

        // 3. Create UpdateProductRequest with:
        //    name = "Updated Laptop"
        //    sku = "LAPTOP-002"
        //    price = 1299.99
        //    description = "Updated description"
        UpdateProductRequest updateProductRequest = new UpdateProductRequest(
                "Updated Laptop",
               "Updated description",
               "LAPTOP-002",
                BigDecimal.valueOf(1299.99)
        );

        ProductResponse expectedResponse = new ProductResponse(
                productId,
                "Updated Laptop",
                "Updated description",
                "LAPTOP-002",
                new BigDecimal("1299.99"),
                "EUR",
                15,
                ProductStatus.ACTIVE,
                null,
                null
        );

        // 4. Mock repository.findById(productId)
        //    to return Optional.of(existingProduct)
        when(productRepository.findById(productId))
                .thenReturn(Optional.of(existingProduct));

        // 5. Mock repository.existsBySku("LAPTOP-002")
        //    to return false
        when(productRepository.existsBySku("LAPTOP-002"))
                .thenReturn(false);

        // 6. Mock repository.saveAndFlush(...)
        //    to return the entity passed to it
        when(productRepository.saveAndFlush(any(ProductEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // 7. Mock productMapper.toResponse(...)
        //    to return an expected ProductResponse
        when(productMapper.toResponse(existingProduct))
                .thenReturn(expectedResponse);
        // Act

        // 8. Call productService.updateProduct(productId, request)
        ProductResponse result = productService.updateProduct(productId, updateProductRequest);
        // Assert

        ArgumentCaptor<ProductEntity> productCaptor =
                ArgumentCaptor.forClass(ProductEntity.class);

        verify(productRepository).saveAndFlush(productCaptor.capture());

        ProductEntity savedProduct = productCaptor.getValue();

        // Verify changed fields
        assertThat(savedProduct.getName()).isEqualTo("Updated Laptop");
        assertThat(savedProduct.getDescription()).isEqualTo("Updated description");
        assertThat(savedProduct.getSku()).isEqualTo("LAPTOP-002");
        assertThat(savedProduct.getPrice())
                .isEqualByComparingTo("1299.99");

        // Verify unchanged fields
        assertThat(savedProduct.getStockQuantity()).isEqualTo(15);
        assertThat(savedProduct.getStatus()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(savedProduct.getCurrency()).isEqualTo("EUR");

        // 11. Verify returned ProductResponse
        // 12. Verify repository interactions
        verify(productRepository).findById(productId);

        verify(productRepository).existsBySku("LAPTOP-002");

        verify(productMapper).toResponse(existingProduct);



    }
}

