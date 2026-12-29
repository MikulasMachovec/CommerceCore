package com.commercecore.product.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private boolean isDuplicateSkuConstraint(Throwable throwable) {
        // 1. Start with the provided exception
        Throwable current = throwable;

        // 2. Loop while current is not null
        while (current != null) {

            // 3. Check whether current is a Hibernate
            //    ConstraintViolationException
            if (current instanceof ConstraintViolationException constraintEx) {

                // 4. Extract the database constraint name
                String constraintName = constraintEx.getConstraintName();

                // 5. Compare it with "uk_products_sku"
                //    Return true only if they match
                if (Objects.equals(constraintName, "uk_products_sku")) return true;

            }

            // 6. Move to the next exception in the cause chain
            current = current.getCause();
        }

        // 7. No matching constraint was found
        return false;
    }

    @ExceptionHandler(DuplicateSkuException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateSku(
            DuplicateSkuException ex
    ) {

        // 1. Create ProblemDetail with HTTP 409
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        // 2. Set a meaningful title
        problemDetail.setTitle("Duplicate sku");
        // 3. Set a safe error description
        problemDetail.setDetail("Product with this SKU already exists");
        // 4. Return ResponseEntity with status 409
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(problemDetail);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException ex
    ) {

        // 1. Create ProblemDetail with HTTP 400 BAD_REQUEST
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        // 2. Set title to "Validation failed"
        problemDetail.setTitle("Validation Failed");
        // 3. Extract field errors from:
        //    ex.getBindingResult().getFieldErrors()
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        // 4. Convert errors into a Map<String, String>
        //    Key = field name
        //    Value = validation error message
        Map<String, String> errors = new HashMap<>();

        for  (FieldError error : fieldErrors) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        // 5. Add the map to ProblemDetail using:
        //    problemDetail.setProperty("errors", errors)
        problemDetail.setProperty("errors", errors);
        // 6. Return ResponseEntity with HTTP 400
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(problemDetail);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolation(
            DataIntegrityViolationException ex
    ) {

        // 1. Determine whether the error is a duplicate SKU
        boolean duplicateSku = isDuplicateSkuConstraint(ex);

        // 2. If duplicateSku is true:
        if (duplicateSku) {

            // 3. Create ProblemDetail with HttpStatus.CONFLICT
            ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);
            // 4. Set title to "Duplicate SKU"
            problemDetail.setTitle("Duplicate sku");
            // 5. Set safe detail:
            //    "A product with this SKU already exists."
            problemDetail.setDetail("A product with this SKU already exists.");

            // 6. Return ResponseEntity with HTTP 409
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(problemDetail);
        }

        // 7. Otherwise, create ProblemDetail with
        //    HttpStatus.INTERNAL_SERVER_ERROR
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        // 8. Set title to "Database operation failed"
        problemDetail.setTitle("Database operation failed");
        // 9. Set a generic detail without SQL information
        problemDetail.setDetail(
                "An unexpected database error occurred."
        );
        // 10. Return ResponseEntity with HTTP 500
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(problemDetail);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleProductNotFound(
            ProductNotFoundException ex
    ) {

        // 1. Create ProblemDetail with HttpStatus.NOT_FOUND
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        // 2. Set title to "Product not found"
        problemDetail.setTitle("Product not found");
        // 3. Set a safe detail message
        //    Avoid revealing whether the product is INACTIVE
        problemDetail.setDetail("The requested product could not be found.");
        // 4. Return ResponseEntity with HTTP 404
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(problemDetail);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleInvalidPagination(
            IllegalArgumentException ex
    ) {

        // 1. Create ProblemDetail with 400 Bad Request
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        // 2. Set title to "Invalid request parameters"
        problemDetail.setTitle("Invalid request parameters");
        // 3. Set a safe detail message
        //    Avoid exposing arbitrary exception messages
        problemDetail.setDetail("Invalid request parameters");
        // 4. Return ResponseEntity with HTTP 400
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(problemDetail);
    }
}

