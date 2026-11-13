package com.campus.marketplace.cart;

public class InvalidQuantityException extends RuntimeException {

    public InvalidQuantityException() {
        super("Quantity must be at least 1");
    }
}
