package com.campus.marketplace.web;

import com.campus.marketplace.catalogue.AdminProductService;
import com.campus.marketplace.catalogue.CategoryNotFoundException;
import com.campus.marketplace.catalogue.ProductNotFoundException;
import com.campus.marketplace.security.SecurityConfig;
import com.campus.marketplace.web.dto.AdminProductResponse;
import com.campus.marketplace.web.dto.CategorySummary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminProductController.class)
@Import({SecurityConfig.class, RestExceptionHandler.class})
class AdminProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminProductService adminProductService;

    @Test
    void guestCannotListProducts() throws Exception {
        mockMvc.perform(get("/api/admin/products"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication required"));
        verify(adminProductService, never()).listProducts();
    }

    @Test
    void studentCannotManageProducts() throws Exception {
        mockMvc.perform(get("/api/admin/products").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/products")
                        .with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(false)))
                .andExpect(status().isForbidden());
        verify(adminProductService, never()).listProducts();
        verify(adminProductService, never()).createProduct(any());
    }

    @Test
    void administratorCanListHiddenAndVisibleProducts() throws Exception {
        when(adminProductService.listProducts()).thenReturn(List.of(sample(15L, false), sample(16L, true)));

        mockMvc.perform(get("/api/admin/products").with(ApiSecurity.administrator(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].hidden").value(false))
                .andExpect(jsonPath("$[1].id").value(16))
                .andExpect(jsonPath("$[1].hidden").value(true))
                .andExpect(jsonPath("$[1].category.code").value("stationery"))
                .andExpect(jsonPath("$[1].featured").value(false));
    }

    @Test
    void administratorCanCreateAProduct() throws Exception {
        when(adminProductService.createProduct(any())).thenReturn(sample(15L, false));

        mockMvc.perform(post("/api/admin/products")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(false)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.name").value("Campus Notebook"))
                .andExpect(jsonPath("$.hidden").value(false));
    }

    @Test
    void administratorCanUpdateAndHideAProduct() throws Exception {
        when(adminProductService.updateProduct(org.mockito.ArgumentMatchers.eq(15L), any())).thenReturn(sample(15L, true));

        mockMvc.perform(put("/api/admin/products/15")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.hidden").value(true));
    }

    @Test
    void postAndPutRequireCsrf() throws Exception {
        mockMvc.perform(post("/api/admin/products")
                        .with(ApiSecurity.administratorWithoutCsrf(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(false)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("CSRF")));
        mockMvc.perform(put("/api/admin/products/15")
                        .with(ApiSecurity.administratorWithoutCsrf(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(true)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("CSRF")));
        verify(adminProductService, never()).createProduct(any());
        verify(adminProductService, never()).updateProduct(any(), any());
    }

    @Test
    void invalidProductDataIsRejected() throws Exception {
        mockMvc.perform(post("/api/admin/products")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":2,"name":"  ","description":"x","price":-1,"stock":-3,"featured":true,"hidden":false}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
        verify(adminProductService, never()).createProduct(any());
    }

    @Test
    void missingCategoryReturnsNotFound() throws Exception {
        when(adminProductService.createProduct(any())).thenThrow(new CategoryNotFoundException(99L));

        mockMvc.perform(post("/api/admin/products")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(false)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Category not found"))
                .andExpect(jsonPath("$.categoryId").value(99));
    }

    @Test
    void missingProductReturnsNotFound() throws Exception {
        when(adminProductService.updateProduct(org.mockito.ArgumentMatchers.eq(44L), any()))
                .thenThrow(new ProductNotFoundException(44L));

        mockMvc.perform(put("/api/admin/products/44")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(true)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found"))
                .andExpect(jsonPath("$.productId").value(44));
    }

    private static String productJson(boolean hidden) {
        return """
                {"categoryId":2,"name":"Campus Notebook","description":"A4 notebook","price":12.50,"stock":8,"campusPickupNotes":"Library desk","featured":false,"hidden":%s}
                """.formatted(hidden);
    }

    private static AdminProductResponse sample(Long id, boolean hidden) {
        return new AdminProductResponse(
                id,
                new CategorySummary(2L, "stationery", "stationery"),
                "Campus Notebook",
                "A4 notebook",
                new BigDecimal("12.50"),
                8,
                "Library desk",
                false,
                hidden
        );
    }
}
