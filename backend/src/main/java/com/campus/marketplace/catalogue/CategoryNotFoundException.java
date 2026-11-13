package com.campus.marketplace.catalogue;

public class CategoryNotFoundException extends RuntimeException {

    private final Long categoryId;

    public CategoryNotFoundException(Long categoryId) {
        super("Category not found");
        this.categoryId = categoryId;
    }

    public Long getCategoryId() {
        return categoryId;
    }
}
