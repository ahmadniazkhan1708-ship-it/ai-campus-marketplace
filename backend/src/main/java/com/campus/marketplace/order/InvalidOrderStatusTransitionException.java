package com.campus.marketplace.order;

public class InvalidOrderStatusTransitionException extends RuntimeException {

    private final Long orderId;

    public InvalidOrderStatusTransitionException(Long orderId) {
        super("Order cannot be marked ready for pickup");
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }
}
