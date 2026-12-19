package com.commercecore.product.repository;

import com.commercecore.product.entity.ProductEntity;
import com.commercecore.product.enums.ProductStatus;
import com.commercecore.product.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.mysql.MySQLContainer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@DataJpaTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class ProductRepositoryTest {

    @Container
    @ServiceConnection
    static final MySQLContainer mysql =
            new MySQLContainer("mysql:8.4");

    @Autowired
    private ProductRepository productRepository;


    private ProductEntity createProduct(
            String name,
            String sku,
            ProductStatus status,
            BigDecimal price
    ) {

        // 1. Create a ProductEntity
        ProductEntity productEntity = new ProductEntity();

        // 2. Set name and SKU
        productEntity.setName(name);
        productEntity.setSku(sku);

        // 3. Assign valid default price and currency
        productEntity.setPrice(price);
        productEntity.setCurrency("EUR");

        // 4. Set initial stock quantity
        productEntity.setStockQuantity(1);

        // 5. Set status
        productEntity.setStatus(status);
        // 6. Return the entity
        return productEntity;
    }


    @Test
    void shouldSaveAndFindProductBySku() {

        // Arrange

        // 1. Create a ProductEntity
        ProductEntity product = createProduct(
                "Gaming Laptop",
                "LAPTOP-001",
                ProductStatus.ACTIVE,
                BigDecimal.valueOf(1299.99));

        // Act

        // 3. Save product to database
        //    Use saveAndFlush()
        productRepository.saveAndFlush(product);

        // 4. Retrieve product using findBySku()
        Optional<ProductEntity> savedProduct =
                productRepository.findBySku("LAPTOP-001");
        // Assert

        // 5. Verify product was found
        assertThat(savedProduct).isPresent();
        ProductEntity result = savedProduct.orElseThrow();

        // 6. Verify SKU matches
        assertThat(result.getSku()).isEqualTo("LAPTOP-001");

        // 7. Verify price matches
        assertThat(result.getPrice())
                .isEqualByComparingTo(new BigDecimal("1299.99"));

        // 8. Verify stock quantity matches
        assertThat(result.getStockQuantity()).isEqualTo(10);
    }

    @Test
    void shouldRejectDuplicateSku() {

        // Arrange

        // 1. Create first ProductEntity
        //    SKU = "LAPTOP-001"
        //    Set all required fields
        ProductEntity firstProduct = createProduct(
                "Gaming Laptop",
                "LAPTOP-001",
                ProductStatus.ACTIVE,
                BigDecimal.valueOf(1299.99));

        // 2. Create second ProductEntity
        //    SKU = "LAPTOP-001"
        //    Use a different name
        //    Set all required fields
        ProductEntity secondProduct = createProduct(
                "Office Laptop",
                "LAPTOP-001",
                ProductStatus.ACTIVE,
                BigDecimal.valueOf(1200.00));

        // Act

        // 3. Save and flush the first product
        productRepository.saveAndFlush(firstProduct);

        // Assert

        // 4. Verify that Spring throws
        //    DataIntegrityViolationException
        assertThatThrownBy(() -> {
            productRepository.saveAndFlush(secondProduct);
        }).isInstanceOf(DataIntegrityViolationException.class);
    }


    @Test
    void shouldFindOnlyActiveProducts() {

        // Arrange

        // 1. Create three ProductEntity objects:

        //    - Gaming Laptop: ACTIVE, SKU LAPTOP-001
        ProductEntity gamingLaptop = createProduct(
                "Gaming Laptop",
                "LAPTOP-001",
                ProductStatus.ACTIVE,
                BigDecimal.valueOf(1299.99));

        //    - Office Laptop: INACTIVE, SKU LAPTOP-002
        ProductEntity officeLaptop = createProduct(
                "Office Laptop",
                "LAPTOP-002",
                ProductStatus.INACTIVE,
                BigDecimal.valueOf(1200.00));

        //    - Gaming Mouse: ACTIVE, SKU MOUSE-001
        ProductEntity gamingMouse = createProduct(
                "Gaming Mouse",
                "MOUSE-001",
                ProductStatus.ACTIVE,
                BigDecimal.valueOf(32.99));
        //
        //    Set all required fields and use valid prices.

        // 2. Save all three products using saveAllAndFlush()
        productRepository.saveAllAndFlush(
                List.of(gamingLaptop, officeLaptop, gamingMouse)
        );

        // Act

        // 3. Call findAllByStatus(ProductStatus.ACTIVE)
        //    Store the returned List<ProductEntity>
        List<ProductEntity> allProducts = productRepository.findAllByStatus(ProductStatus.ACTIVE);

        // Assert

        // 4. Verify the list contains exactly two products
        assertThat(allProducts).hasSize(2);

        // 5. Verify the returned products have status ACTIVE
        assertThat(allProducts).allSatisfy(product -> {
            assertThat(product.getStatus()).isEqualTo(ProductStatus.ACTIVE);
        });

        // 6. Verify their SKUs are:
        //    LAPTOP-001 and MOUSE-001
        assertThat(allProducts)
                .extracting(ProductEntity::getSku)
                .containsExactlyInAnyOrder("LAPTOP-001", "MOUSE-001");
    }

}
