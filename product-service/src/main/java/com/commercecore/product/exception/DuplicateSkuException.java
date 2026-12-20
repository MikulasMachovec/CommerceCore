package com.commercecore.product.exception;

public class DuplicateSkuException extends RuntimeException {
    public DuplicateSkuException() {
        super("Product with this SKU already exists");
    }
}
