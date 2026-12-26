package com.commercecore.product.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {

        // 1. Instantiate GlobalExceptionHandler
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldReturnConflictForDuplicateSkuConstraint() {

        // Arrange

        // 1. Create a Hibernate ConstraintViolationException
        //    with constraintName = "uk_products_sku"
        SQLException sqlException = new SQLException(
                "Duplicate entry 'LAPTOP-001'",
                "23000",
                1062
        );

        ConstraintViolationException hibernateException =
                new ConstraintViolationException(
                        "Could not insert product",
                        sqlException,
                        "uk_products_sku"
                );
        // 2. Wrap it in Spring's DataIntegrityViolationException
        DataIntegrityViolationException springException =
                new DataIntegrityViolationException(
                        "Database constraint violation",
                        hibernateException
                );

        // Act

        // 3. Call handler.handleDataIntegrityViolation(exception)
        ResponseEntity<ProblemDetail> response = handler.handleDataIntegrityViolation(springException);
        // Assert

        // 4. Verify HTTP status = 409
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        // 5. Verify ProblemDetail title
        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody().getTitle())
                .isEqualTo("Duplicate sku");

        // 6. Verify SQL information is not exposed
        assertThat(response.getBody().getDetail())
                .doesNotContain("Duplicate entry");
    }

    @Test
    void shouldReturnInternalServerErrorForPriceConstraint() {

        // Arrange

        // 1. Create SQLException representing a price
        //    constraint violation
        SQLException sqlException = new SQLException(
                "Check constraint 'chk_products_price' is violated",
                "HY000",
                3819
        );

        // 2. Create Hibernate ConstraintViolationException
        //    with constraintName = "chk_products_price"
        ConstraintViolationException hibernateException =
                new ConstraintViolationException(
                        "Could not insert product",
                        sqlException,
                        "chk_products_price"
                );
        // 3. Wrap it in DataIntegrityViolationException
        DataIntegrityViolationException springException =
                new DataIntegrityViolationException(
                        "Database constraint violation",
                        hibernateException
                );

        // Act

        // 4. Call handler.handleDataIntegrityViolation(...)
        ResponseEntity<ProblemDetail> response = handler.handleDataIntegrityViolation(springException);
        // Assert

        // 5. Verify HTTP status = 500
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);

        // 6. Verify title = "Database operation failed"
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle())
                .isEqualTo("Database operation failed");

        // 7. Verify response detail contains only
        //    the generic, safe error message
        assertThat(response.getBody().getDetail())
                .doesNotContain("Check constraint");
    }

    @Test
    void shouldReturnInternalServerErrorForUnknownDatabaseError() {

        // Arrange

        // 1. Create DataIntegrityViolationException directly
        //    with message "Internal database details"

        DataIntegrityViolationException springException =
                new DataIntegrityViolationException(
                        "Internal database details"
                );

        // Act

        // 2. Call handler.handleDataIntegrityViolation(...)
        ResponseEntity<ProblemDetail> response = handler.handleDataIntegrityViolation(springException);
        // Assert

        // 3. Verify HTTP status = 500
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        // 4. Verify the response doesn't expose
        //    "Internal database details"
        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody().getTitle())
                .isEqualTo("Database operation failed");

        assertThat(response.getBody().getDetail())
                .isEqualTo("An unexpected database error occurred.");

        assertThat(response.getBody().getDetail())
                .doesNotContain("Internal database details");
    }
}
