package com.campus.marketplace.catalogue;

public class ProductNotFoundException extends RuntimeException {

    private final Long productId;

    public ProductNotFoundException(Long productId) {
        super("Product not found");
        this.productId = productId;
    }

    public Long getProductId() {
        return productId;
    }
}
