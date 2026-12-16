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

    @Test
    void shouldSaveAndFindProductBySku() {

        // Arrange

        // 1. Create a ProductEntity
        ProductEntity product = new ProductEntity();
        // 2. Set required fields:
        //    name = "Gaming Laptop"
        //    sku = "LAPTOP-001"
        //    price = BigDecimal("1299.99")
        //    currency = "EUR"
        //    stockQuantity = 10
        //    status = ACTIVE
        product.setName("Gaming Laptop");
        product.setSku("LAPTOP-001");
        product.setPrice(BigDecimal.valueOf(1299.99));
        product.setCurrency("EUR");
        product.setStockQuantity(10);
        product.setStatus(ProductStatus.ACTIVE);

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
        ProductEntity firstProduct = new ProductEntity();
        firstProduct.setName("Gaming Laptop");
        firstProduct.setSku("LAPTOP-001");
        firstProduct.setPrice(BigDecimal.valueOf(1299.99));
        firstProduct.setCurrency("EUR");
        firstProduct.setStockQuantity(10);
        firstProduct.setStatus(ProductStatus.ACTIVE);

        // 2. Create second ProductEntity
        //    SKU = "LAPTOP-001"
        //    Use a different name
        //    Set all required fields
        ProductEntity secondProduct = new ProductEntity();
        secondProduct.setName("Office Laptop");
        secondProduct.setSku("LAPTOP-001");
        secondProduct.setPrice(BigDecimal.valueOf(1200.00));
        secondProduct.setCurrency("EUR");
        secondProduct.setStockQuantity(10);
        secondProduct.setStatus(ProductStatus.ACTIVE);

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
        ProductEntity gamingLaptop = new ProductEntity();
        gamingLaptop.setName("Gaming Laptop");
        gamingLaptop.setSku("LAPTOP-001");
        gamingLaptop.setPrice(BigDecimal.valueOf(1299.99));
        gamingLaptop.setCurrency("EUR");
        gamingLaptop.setStockQuantity(1);
        gamingLaptop.setStatus(ProductStatus.ACTIVE);

        //    - Office Laptop: INACTIVE, SKU LAPTOP-002
        ProductEntity officeLaptop = new ProductEntity();
        officeLaptop.setName("Office Laptop");
        officeLaptop.setSku("LAPTOP-002");
        officeLaptop.setPrice(BigDecimal.valueOf(1000.00));
        officeLaptop.setCurrency("EUR");
        officeLaptop.setStockQuantity(1);
        officeLaptop.setStatus(ProductStatus.INACTIVE);

        //    - Gaming Mouse: ACTIVE, SKU MOUSE-001
        ProductEntity gamingMouse = new ProductEntity();
        gamingMouse.setName("Gaming Mouse");
        gamingMouse.setSku("MOUSE-001");
        gamingMouse.setPrice(BigDecimal.valueOf(32.99));
        gamingMouse.setCurrency("EUR");
        gamingMouse.setStockQuantity(1);
        gamingMouse.setStatus(ProductStatus.ACTIVE);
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
