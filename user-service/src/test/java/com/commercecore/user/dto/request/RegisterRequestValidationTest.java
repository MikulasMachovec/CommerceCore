package com.commercecore.user.dto.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory =
                Validation.buildDefaultValidatorFactory();

        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidRegistrationRequest() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "John",
                "Doe",
                "john@example.com",
                "SecurePassword123!"
        );

        // Act
        var violations = validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "invalid-email",
            "john@",
            "@example.com",
            "   "
    })
    void shouldRejectInvalidEmail(String email) {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "John",
                "Doe",
                email,
                "SecurePassword123!"
        );

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations =
                validator.validate(request);

        // Assert
        assertThat(violations)
                .isNotEmpty()
                .anyMatch(violation ->
                        violation.getPropertyPath()
                                .toString()
                                .equals("email")
                );
    }
}
