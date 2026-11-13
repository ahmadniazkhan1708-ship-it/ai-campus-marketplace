package com.campus.marketplace.catalogue;

import com.campus.marketplace.domain.Category;
import com.campus.marketplace.repository.CategoryRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CampusCategoryInitializer implements ApplicationRunner {

    static final CategoryDefinition[] REQUIRED_CATEGORIES = {
            new CategoryDefinition("textbooks", "textbooks and course materials", 1),
            new CategoryDefinition("dormitory", "dormitory essentials", 2),
            new CategoryDefinition("stationery", "stationery", 3),
            new CategoryDefinition("snacks", "campus snacks", 4),
            new CategoryDefinition("second-hand", "a small second-hand zone", 5)
    };

    private final CategoryRepository categoryRepository;

    public CampusCategoryInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        ensureRequiredCategories();
    }

    void ensureRequiredCategories() {
        for (CategoryDefinition definition : REQUIRED_CATEGORIES) {
            if (categoryRepository.existsByCode(definition.code())) {
                continue;
            }
            Category category = new Category();
            category.setCode(definition.code());
            category.setName(definition.name());
            category.setSortOrder(definition.sortOrder());
            categoryRepository.save(category);
        }
    }

    record CategoryDefinition(String code, String name, int sortOrder) {
    }
}
