package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        String campusPickupNotes,
        boolean featured,
        CategorySummary category
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCampusPickupNotes(),
                product.isFeatured(),
                CategorySummary.from(product.getCategory())
        );
    }
}
