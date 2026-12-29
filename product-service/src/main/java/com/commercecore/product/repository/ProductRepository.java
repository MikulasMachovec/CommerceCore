package com.commercecore.product.repository;

import com.commercecore.product.entity.ProductEntity;
import com.commercecore.product.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {

    Optional<ProductEntity> findBySku(String sku);

    boolean existsBySku(String sku);

    List<ProductEntity> findAllByStatus(ProductStatus status);

    Page<ProductEntity> findAllByStatus(ProductStatus status, Pageable pageable);
}
