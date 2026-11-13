package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.Category;

public record CategoryResponse(Long id, String code, String name, Integer sortOrder) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getSortOrder()
        );
    }
}
