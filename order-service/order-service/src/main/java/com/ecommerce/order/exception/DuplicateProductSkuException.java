package com.ecommerce.order.exception;

public class DuplicateProductSkuException extends RuntimeException {

    public DuplicateProductSkuException(String message) {
        super(message);
    }
}