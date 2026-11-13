package com.campus.marketplace.catalogue;

import com.campus.marketplace.domain.Category;
import com.campus.marketplace.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampusCategoryInitializerTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Test
    void createsOnlyTheFiveRequiredCategories() {
        when(categoryRepository.existsByCode(any())).thenReturn(false);
        CampusCategoryInitializer initializer = new CampusCategoryInitializer(categoryRepository);

        initializer.ensureRequiredCategories();

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository, org.mockito.Mockito.times(5)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(Category::getCode, Category::getName, Category::getSortOrder)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("textbooks", "textbooks and course materials", 1),
                        org.assertj.core.groups.Tuple.tuple("dormitory", "dormitory essentials", 2),
                        org.assertj.core.groups.Tuple.tuple("stationery", "stationery", 3),
                        org.assertj.core.groups.Tuple.tuple("snacks", "campus snacks", 4),
                        org.assertj.core.groups.Tuple.tuple("second-hand", "a small second-hand zone", 5)
                );
    }

    @Test
    void doesNotOverwriteAnExistingCategory() {
        when(categoryRepository.existsByCode("stationery")).thenReturn(true);
        when(categoryRepository.existsByCode(org.mockito.ArgumentMatchers.argThat(code -> !"stationery".equals(code))))
                .thenReturn(false);
        CampusCategoryInitializer initializer = new CampusCategoryInitializer(categoryRepository);

        initializer.ensureRequiredCategories();

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository, org.mockito.Mockito.times(4)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(Category::getCode)
                .containsExactly("textbooks", "dormitory", "snacks", "second-hand");
        verify(categoryRepository, never()).save(org.mockito.ArgumentMatchers.argThat(
                category -> "stationery".equals(category.getCode())
        ));
    }

    @Test
    void doesNothingWhenAllRequiredCategoriesExist() {
        when(categoryRepository.existsByCode(any())).thenReturn(true);

        new CampusCategoryInitializer(categoryRepository).ensureRequiredCategories();

        verify(categoryRepository, never()).save(any());
        assertThat(List.of(CampusCategoryInitializer.REQUIRED_CATEGORIES)).hasSize(5);
    }
}
