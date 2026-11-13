package com.campus.marketplace.catalogue;

import com.campus.marketplace.domain.Category;
import com.campus.marketplace.domain.Product;
import com.campus.marketplace.repository.CategoryRepository;
import com.campus.marketplace.repository.ProductRepository;
import com.campus.marketplace.web.dto.AdminProductRequest;
import com.campus.marketplace.web.dto.AdminProductResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    private AdminProductService adminProductService;

    @BeforeEach
    void setUp() {
        adminProductService = new AdminProductService(productRepository, categoryRepository);
    }

    @Test
    void listIncludesHiddenAndVisibleProducts() {
        Product visible = product(4L, category(2L), "Notebook", false);
        Product hidden = product(9L, category(2L), "Old Textbook", true);
        when(productRepository.findAllByOrderByIdAsc()).thenReturn(List.of(visible, hidden));

        List<AdminProductResponse> products = adminProductService.listProducts();

        assertThat(products).extracting(AdminProductResponse::name).containsExactly("Notebook", "Old Textbook");
        assertThat(products).extracting(AdminProductResponse::hidden).containsExactly(false, true);
        assertThat(products.getFirst().category().code()).isEqualTo("stationery");
    }

    @Test
    void createSavesAProductInAnExistingCategory() {
        Category category = category(2L);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product saved = invocation.getArgument(0);
            setId(saved, 15L);
            return saved;
        });

        AdminProductResponse response = adminProductService.createProduct(request(2L, "Campus Notebook", false));

        assertThat(response.id()).isEqualTo(15L);
        assertThat(response.name()).isEqualTo("Campus Notebook");
        assertThat(response.price()).isEqualByComparingTo("12.50");
        assertThat(response.stock()).isEqualTo(8);
        assertThat(response.featured()).isFalse();
        assertThat(response.hidden()).isFalse();
        assertThat(response.category().id()).isEqualTo(2L);
        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getCategory()).isSameAs(category);
    }

    @Test
    void updateCanHideAndUnhideWithoutDeletingTheProduct() {
        Category category = category(2L);
        Product existing = product(15L, category, "Campus Notebook", false);
        when(productRepository.findById(15L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(productRepository.save(existing)).thenReturn(existing);

        AdminProductResponse hidden = adminProductService.updateProduct(15L, request(2L, "Campus Notebook", true));

        assertThat(hidden.id()).isEqualTo(15L);
        assertThat(hidden.hidden()).isTrue();
        assertThat(existing.isHidden()).isTrue();
        verify(productRepository, never()).delete(any());

        AdminProductResponse visible = adminProductService.updateProduct(15L, request(2L, "Updated Notebook", false));

        assertThat(visible.id()).isEqualTo(15L);
        assertThat(visible.name()).isEqualTo("Updated Notebook");
        assertThat(visible.hidden()).isFalse();
        assertThat(existing.getId()).isEqualTo(15L);
    }

    @Test
    void createRejectsAMissingCategory() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminProductService.createProduct(request(99L, "Notebook", false)))
                .isInstanceOf(CategoryNotFoundException.class)
                .extracting("categoryId")
                .isEqualTo(99L);
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateRejectsAMissingProduct() {
        when(productRepository.findById(44L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminProductService.updateProduct(44L, request(2L, "Notebook", true)))
                .isInstanceOf(ProductNotFoundException.class)
                .extracting("productId")
                .isEqualTo(44L);
        verify(productRepository, never()).save(any());
    }

    private static AdminProductRequest request(Long categoryId, String name, boolean hidden) {
        return new AdminProductRequest(
                categoryId,
                name,
                "A4 notebook",
                new BigDecimal("12.50"),
                8,
                "Library desk",
                false,
                hidden
        );
    }

    private static Category category(Long id) {
        Category category = new Category();
        setId(category, id);
        category.setCode("stationery");
        category.setName("stationery");
        return category;
    }

    private static Product product(Long id, Category category, String name, boolean hidden) {
        Product product = new Product();
        setId(product, id);
        product.setCategory(category);
        product.setName(name);
        product.setPrice(new BigDecimal("12.50"));
        product.setStock(8);
        product.setHidden(hidden);
        product.setFeatured(false);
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
