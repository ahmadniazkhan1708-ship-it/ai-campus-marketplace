package com.campus.marketplace.catalogue;

import com.campus.marketplace.domain.Category;
import com.campus.marketplace.domain.Product;
import com.campus.marketplace.repository.CategoryRepository;
import com.campus.marketplace.repository.ProductRepository;
import com.campus.marketplace.web.dto.ProductResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogueServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CatalogueService catalogueService;

    @Test
    void listCategoriesMapsRepositoryResults() {
        Category category = category(1L, "stationery", "Stationery", 3);
        when(categoryRepository.findAllByOrderBySortOrderAscNameAsc()).thenReturn(List.of(category));

        assertThat(catalogueService.listCategories())
                .singleElement()
                .satisfies(response -> {
                    assertThat(response.id()).isEqualTo(1L);
                    assertThat(response.code()).isEqualTo("stationery");
                    assertThat(response.name()).isEqualTo("Stationery");
                    assertThat(response.sortOrder()).isEqualTo(3);
                });
    }

    @Test
    void listVisibleProductsWithoutCategoryUsesAllVisibleQuery() {
        when(productRepository.findByHiddenFalseOrderByIdAsc()).thenReturn(List.of(visibleProduct()));

        List<ProductResponse> products = catalogueService.listVisibleProducts(null);

        assertThat(products).hasSize(1);
        assertThat(products.getFirst().name()).isEqualTo("Campus Notebook");
        verify(productRepository).findByHiddenFalseOrderByIdAsc();
    }

    @Test
    void listVisibleProductsWithCategoryFiltersByCategory() {
        when(productRepository.findByHiddenFalseAndCategory_IdOrderByIdAsc(8L)).thenReturn(List.of());

        assertThat(catalogueService.listVisibleProducts(8L)).isEmpty();
        verify(productRepository).findByHiddenFalseAndCategory_IdOrderByIdAsc(8L);
    }

    @Test
    void getVisibleProductReturnsMappedProduct() {
        when(productRepository.findByIdAndHiddenFalse(4L)).thenReturn(Optional.of(visibleProduct()));

        ProductResponse response = catalogueService.getVisibleProduct(4L);

        assertThat(response.id()).isEqualTo(4L);
        assertThat(response.price()).isEqualByComparingTo("12.50");
        assertThat(response.stock()).isEqualTo(7);
        assertThat(response.campusPickupNotes()).isEqualTo("East gate pickup");
        assertThat(response.category().code()).isEqualTo("stationery");
    }

    @Test
    void getVisibleProductThrowsWhenMissingOrHidden() {
        when(productRepository.findByIdAndHiddenFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> catalogueService.getVisibleProduct(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .extracting("productId")
                .isEqualTo(99L);
    }

    private static Category category(Long id, String code, String name, Integer sortOrder) {
        Category category = new Category();
        category.setCode(code);
        category.setName(name);
        category.setSortOrder(sortOrder);
        setId(category, id);
        return category;
    }

    private static Product visibleProduct() {
        Product product = new Product();
        setId(product, 4L);
        product.setCategory(category(2L, "stationery", "Stationery", 1));
        product.setName("Campus Notebook");
        product.setDescription("A4 lined notebook");
        product.setPrice(new BigDecimal("12.50"));
        product.setStock(7);
        product.setCampusPickupNotes("East gate pickup");
        product.setHidden(false);
        product.setFeatured(true);
        return product;
    }

    private static void setId(Object entity, Long id) {
        try {
            var field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
