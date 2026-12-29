package com.commercecore.product.service;

import com.commercecore.product.dto.CreateProductRequest;
import com.commercecore.product.dto.PagedProductResponse;
import com.commercecore.product.dto.ProductResponse;
import com.commercecore.product.entity.ProductEntity;
import com.commercecore.product.enums.ProductStatus;
import com.commercecore.product.exception.DuplicateSkuException;
import com.commercecore.product.exception.ProductNotFoundException;
import com.commercecore.product.mapper.ProductMapper;
import com.commercecore.product.repository.ProductRepository;
import com.commercecore.product.service.interfaces.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        // 1. Normalize the SKU
        //    - trim whitespace
        //    - convert to uppercase using Locale.ROOT
        String normalizedSKU = request.sku()
                .trim()
                .toUpperCase(Locale.ROOT);

        // 2. Check if normalized SKU already exists
        //    - productRepository.existsBySku(...)
        //    - if true, throw DuplicateSkuException
        if (productRepository.existsBySku(normalizedSKU)) {
            throw new DuplicateSkuException();
        }

        // 3. Create ProductEntity
        ProductEntity newProduct = productMapper.toEntity(request);

        String description = request.description();
        if (description != null) {
            description = description.trim();
        }

        newProduct.setName(request.name().trim());
        newProduct.setDescription(description);
        newProduct.setSku(normalizedSKU);
        newProduct.setCurrency("EUR");
        newProduct.setStatus(ProductStatus.ACTIVE);

        // 6. Save the entity
        //    - consider saveAndFlush() for constraint detection
        ProductEntity savedProduct = productRepository.saveAndFlush(newProduct);

        // 7. Map the saved entity to ProductResponse

        // 8. Return ProductResponse
        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID productId) {

        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new ProductNotFoundException(productId);
        }

        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedProductResponse getActiveProducts(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page must be greater than or equal to 0");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("name").ascending()
        );

        Page<ProductEntity> productsPage  = productRepository.findAllByStatus(
                ProductStatus.ACTIVE,
                pageable
        );

        Page<ProductResponse> responsePage =
                productsPage.map(productMapper::toResponse);

        List<ProductResponse> productResponseList = responsePage.getContent();

        return new PagedProductResponse(
                productResponseList,
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
    }
}
