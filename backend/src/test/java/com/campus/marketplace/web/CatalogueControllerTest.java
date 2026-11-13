package com.campus.marketplace.web;

import com.campus.marketplace.catalogue.CatalogueService;
import com.campus.marketplace.security.SecurityConfig;
import com.campus.marketplace.catalogue.ProductNotFoundException;
import com.campus.marketplace.web.dto.CategoryResponse;
import com.campus.marketplace.web.dto.CategorySummary;
import com.campus.marketplace.web.dto.ProductResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CatalogueController.class)
@Import({SecurityConfig.class, RestExceptionHandler.class})
class CatalogueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogueService catalogueService;

    @Test
    void listCategoriesReturnsOk() throws Exception {
        when(catalogueService.listCategories())
                .thenReturn(List.of(new CategoryResponse(1L, "snacks", "Campus snacks", 4)));

        mockMvc.perform(get("/api/categories").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].code").value("snacks"))
                .andExpect(jsonPath("$[0].name").value("Campus snacks"));
    }

    @Test
    void listProductsSupportsCategoryFilter() throws Exception {
        when(catalogueService.listVisibleProducts(3L)).thenReturn(List.of(sampleProduct()));

        mockMvc.perform(get("/api/products").param("categoryId", "3").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Campus Notebook"))
                .andExpect(jsonPath("$[0].category.id").value(3));
    }

    @Test
    void listProductsWithoutFilterReturnsOk() throws Exception {
        when(catalogueService.listVisibleProducts(null)).thenReturn(List.of());

        mockMvc.perform(get("/api/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getProductReturnsOk() throws Exception {
        when(catalogueService.getVisibleProduct(10L)).thenReturn(sampleProduct());

        mockMvc.perform(get("/api/products/10").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(12.50))
                .andExpect(jsonPath("$.stock").value(7))
                .andExpect(jsonPath("$.campusPickupNotes").value("East gate pickup"))
                .andExpect(jsonPath("$.description").value("A4 lined notebook"));
    }

    @Test
    void getProductReturnsNotFound() throws Exception {
        when(catalogueService.getVisibleProduct(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/products/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product not found"))
                .andExpect(jsonPath("$.productId").value(99));
    }

    private static ProductResponse sampleProduct() {
        return new ProductResponse(
                10L,
                "Campus Notebook",
                "A4 lined notebook",
                new BigDecimal("12.50"),
                7,
                "East gate pickup",
                false,
                new CategorySummary(3L, "stationery", "Stationery")
        );
    }
}
