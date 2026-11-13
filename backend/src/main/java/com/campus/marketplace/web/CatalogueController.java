package com.campus.marketplace.web;

import com.campus.marketplace.catalogue.CatalogueService;
import com.campus.marketplace.web.dto.CategoryResponse;
import com.campus.marketplace.web.dto.ProductResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogueController {

    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/categories")
    public List<CategoryResponse> listCategories() {
        return catalogueService.listCategories();
    }

    @GetMapping("/products")
    public List<ProductResponse> listProducts(@RequestParam(required = false) Long categoryId) {
        return catalogueService.listVisibleProducts(categoryId);
    }

    @GetMapping("/products/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return catalogueService.getVisibleProduct(id);
    }
}
