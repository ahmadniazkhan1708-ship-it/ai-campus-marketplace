package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.Category;

public record CategorySummary(Long id, String code, String name) {

    public static CategorySummary from(Category category) {
        return new CategorySummary(category.getId(), category.getCode(), category.getName());
    }
}
