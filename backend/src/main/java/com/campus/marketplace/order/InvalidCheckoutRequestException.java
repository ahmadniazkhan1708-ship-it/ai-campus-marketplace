package com.campus.marketplace.order;

public class InvalidCheckoutRequestException extends RuntimeException {

    public InvalidCheckoutRequestException(String message) {
        super(message);
    }
}
