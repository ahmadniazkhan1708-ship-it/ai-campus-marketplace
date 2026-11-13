package com.campus.marketplace.repository;

import com.campus.marketplace.domain.Category;
import com.campus.marketplace.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findsOnlyVisibleProductsAndSupportsCategoryFilter() {
        String suffix = Long.toString(System.nanoTime());
        Category stationery = persistCategory("stationery-" + suffix, "Stationery", 1);
        Category snacks = persistCategory("snacks-" + suffix, "Campus snacks", 2);
        persistProduct(stationery, "Visible Notebook", false);
        persistProduct(stationery, "Hidden Notebook", true);
        persistProduct(snacks, "Visible Snack", false);
        entityManager.flush();
        entityManager.clear();

        assertThat(productRepository.findByHiddenFalseOrderByIdAsc())
                .extracting(Product::getName)
                .containsExactly("Visible Notebook", "Visible Snack");

        assertThat(productRepository.findByHiddenFalseAndCategory_IdOrderByIdAsc(stationery.getId()))
                .extracting(Product::getName)
                .containsExactly("Visible Notebook");

        Long visibleId = productRepository.findByHiddenFalseOrderByIdAsc().getFirst().getId();
        assertThat(productRepository.findByIdAndHiddenFalse(visibleId)).isPresent();
        Long hiddenId = productRepository.findAll().stream()
                .filter(Product::isHidden)
                .findFirst()
                .orElseThrow()
                .getId();
        assertThat(productRepository.findByIdAndHiddenFalse(hiddenId)).isEmpty();
        assertThat(productRepository.findAllByOrderByIdAsc())
                .extracting(Product::getName)
                .contains("Visible Notebook", "Hidden Notebook", "Visible Snack");
    }

    private Category persistCategory(String code, String name, int sortOrder) {
        Category category = new Category();
        category.setCode(code);
        category.setName(name);
        category.setSortOrder(sortOrder);
        return entityManager.persist(category);
    }

    private Product persistProduct(Category category, String name, boolean hidden) {
        Product product = new Product();
        product.setCategory(category);
        product.setName(name);
        product.setDescription(name + " description");
        product.setPrice(new BigDecimal("5.00"));
        product.setStock(3);
        product.setCampusPickupNotes("Library pickup");
        product.setHidden(hidden);
        return entityManager.persist(product);
    }
}
