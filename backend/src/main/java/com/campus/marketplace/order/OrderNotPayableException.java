package com.campus.marketplace.order;

public class OrderNotPayableException extends RuntimeException {

    private final Long orderId;

    public OrderNotPayableException(Long orderId, String message) {
        super(message);
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }
}
