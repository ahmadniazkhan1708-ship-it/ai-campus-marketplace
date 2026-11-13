package com.campus.marketplace.order;

public class OrderAccessDeniedException extends RuntimeException {

    private final Long orderId;
    private final Long userId;

    public OrderAccessDeniedException(Long orderId, Long userId) {
        super("Order does not belong to this user");
        this.orderId = orderId;
        this.userId = userId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getUserId() {
        return userId;
    }
}
