package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.Product;

import java.math.BigDecimal;

public record AdminProductResponse(
        Long id,
        CategorySummary category,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        String campusPickupNotes,
        boolean featured,
        boolean hidden
) {

    public static AdminProductResponse from(Product product) {
        return new AdminProductResponse(
                product.getId(),
                CategorySummary.from(product.getCategory()),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCampusPickupNotes(),
                product.isFeatured(),
                product.isHidden()
        );
    }
}
