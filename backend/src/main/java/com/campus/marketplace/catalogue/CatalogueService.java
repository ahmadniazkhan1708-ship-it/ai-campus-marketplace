package com.campus.marketplace.catalogue;

import com.campus.marketplace.domain.Product;
import com.campus.marketplace.repository.CategoryRepository;
import com.campus.marketplace.repository.ProductRepository;
import com.campus.marketplace.web.dto.CategoryResponse;
import com.campus.marketplace.web.dto.ProductResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogueService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CatalogueService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAllByOrderBySortOrderAscNameAsc()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public List<ProductResponse> listVisibleProducts(Long categoryId) {
        List<Product> products = categoryId == null
                ? productRepository.findByHiddenFalseOrderByIdAsc()
                : productRepository.findByHiddenFalseAndCategory_IdOrderByIdAsc(categoryId);
        return products.stream().map(ProductResponse::from).toList();
    }

    public ProductResponse getVisibleProduct(Long id) {
        return productRepository.findByIdAndHiddenFalse(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
