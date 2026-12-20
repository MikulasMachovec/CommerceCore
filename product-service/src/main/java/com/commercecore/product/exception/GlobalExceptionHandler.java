package com.commercecore.product.exception;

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

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateSkuException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateSku(
            DuplicateSkuException ex
    ) {

        // 1. Create ProblemDetail with HTTP 409
        ProblemDetail exception = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        // 2. Set a meaningful title
        exception.setTitle("Duplicate sku");
        // 3. Set a safe error description
        exception.setDetail("Product with this SKU already exists");
        // 4. Return ResponseEntity with status 409
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException ex
    ) {

        // 1. Create ProblemDetail with HTTP 400 BAD_REQUEST
        ProblemDetail exception = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        // 2. Set title to "Validation failed"
        exception.setTitle("Validation Failed");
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
        exception.setProperty("errors", errors);
        // 6. Return ResponseEntity with HTTP 400
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolation(
            DataIntegrityViolationException ex
    ) {

        // 1. Inspect the exception's cause chain

        // 2. Determine whether the database rejected
        //    the UNIQUE SKU constraint: uk_products_sku

        // 3. If this is a confirmed duplicate SKU:
        //    - Create ProblemDetail with HTTP 409
        //    - Use a safe message
        //    - Return the response

        // 4. Otherwise:
        //    - Do not expose SQL details
        //    - Return a generic HTTP 500 response
    }
}

