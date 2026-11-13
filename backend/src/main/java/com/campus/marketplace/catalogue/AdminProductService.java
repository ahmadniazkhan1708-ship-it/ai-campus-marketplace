package com.campus.marketplace.catalogue;

import com.campus.marketplace.domain.Category;
import com.campus.marketplace.domain.Product;
import com.campus.marketplace.repository.CategoryRepository;
import com.campus.marketplace.repository.ProductRepository;
import com.campus.marketplace.web.dto.AdminProductRequest;
import com.campus.marketplace.web.dto.AdminProductResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public AdminProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminProductResponse> listProducts() {
        return productRepository.findAllByOrderByIdAsc().stream()
                .map(AdminProductResponse::from)
                .toList();
    }

    @Transactional
    public AdminProductResponse createProduct(AdminProductRequest request) {
        Product product = new Product();
        apply(product, request);
        return AdminProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public AdminProductResponse updateProduct(Long productId, AdminProductRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        apply(product, request);
        return AdminProductResponse.from(productRepository.save(product));
    }

    private void apply(Product product, AdminProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new CategoryNotFoundException(request.categoryId()));
        product.setCategory(category);
        product.setName(request.name().trim());
        product.setDescription(blankToNull(request.description()));
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCampusPickupNotes(blankToNull(request.campusPickupNotes()));
        product.setFeatured(request.featured());
        product.setHidden(request.hidden());
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
