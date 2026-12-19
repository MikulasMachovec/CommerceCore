package com.commercecore.product.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CreateProductRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {

        // 1. Create a ValidatorFactory
        //    using Validation.buildDefaultValidatorFactory()
        factory = Validation.buildDefaultValidatorFactory();
        // 2. Obtain the Validator
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }


    @Test
    void shouldAcceptValidProductRequest() {

        // Arrange
        // 1. Create CreateProductRequest:
        //    name = "Gaming Laptop"
        //    description = null
        //    sku = "LAPTOP-001"
        //    price = 1299.99
        //    stockQuantity = 10
        CreateProductRequest createProductRequest = new CreateProductRequest(
                "Gaming Laptop",
                null,
                "LAPTOP-001",
                BigDecimal.valueOf(1299.99),
                10
        );
        // Act
        // 2. Call validator.validate(request)
        Set<ConstraintViolation<CreateProductRequest>> violations =
                validator.validate(createProductRequest);
        // Assert
        // 3. Verify that the set of violations is empty
        assertThat(violations).isEmpty();
    }


    @Test
    void shouldRejectInvalidPrice() {

        // Arrange
        // 1. Create request with price = 0.001
        //    Keep all other fields valid
        CreateProductRequest createWrongPriceRequest = new CreateProductRequest(
                "Gaming Laptop",
                null,
                "LAPTOP-001",
                BigDecimal.valueOf(0.001),
                10
        );

        // Act
        // 2. Validate request
        Set<ConstraintViolation<CreateProductRequest>> violations =
                validator.validate(createWrongPriceRequest);

        // Assert
        // 3. Verify violations are not empty
        assertThat(violations).isNotEmpty();

        // 4. Verify at least one violation
        //    concerns the "price" property
        assertThat(violations).anySatisfy(violation -> {
            assertThat(violation.getPropertyPath().toString()).isEqualTo("price");
        });
    }

}
