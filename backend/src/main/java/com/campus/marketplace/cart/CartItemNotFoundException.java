package com.campus.marketplace.cart;

public class CartItemNotFoundException extends RuntimeException {

    private final Long itemId;

    public CartItemNotFoundException(Long itemId) {
        super("Cart item not found");
        this.itemId = itemId;
    }

    public Long getItemId() {
        return itemId;
    }
}
