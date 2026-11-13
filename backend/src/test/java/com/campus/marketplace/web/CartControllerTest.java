package com.campus.marketplace.web;

import com.campus.marketplace.cart.CartItemNotFoundException;
import com.campus.marketplace.cart.CartService;
import com.campus.marketplace.cart.InvalidQuantityException;
import com.campus.marketplace.cart.UserNotFoundException;
import com.campus.marketplace.catalogue.ProductNotFoundException;
import com.campus.marketplace.security.SecurityConfig;
import com.campus.marketplace.web.dto.CartItemResponse;
import com.campus.marketplace.web.dto.CartResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CartController.class)
@Import({SecurityConfig.class, RestExceptionHandler.class})
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    @Test
    void getCartReturnsOk() throws Exception {
        when(cartService.getCart(7L)).thenReturn(new CartResponse(20L, 7L, List.of()));

        mockMvc.perform(get("/api/cart/7").with(ApiSecurity.student(7L)).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void addItemReturnsUpdatedCart() throws Exception {
        when(cartService.addItem(7L, 3L, 2)).thenReturn(sampleCart());

        mockMvc.perform(post("/api/cart/7/items").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":3,"quantity":2}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].productId").value(3))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void updateItemReturnsUpdatedQuantity() throws Exception {
        when(cartService.updateItem(7L, 11L, 4)).thenReturn(sampleCart(4));

        mockMvc.perform(put("/api/cart/7/items/11").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity":4}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(4));
    }

    @Test
    void removeItemReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/cart/7/items/11").with(ApiSecurity.student(7L)))
                .andExpect(status().isNoContent());
        verify(cartService).removeItem(7L, 11L);
    }

    @Test
    void missingUserReturnsNotFound() throws Exception {
        when(cartService.getCart(88L)).thenThrow(new UserNotFoundException(88L));

        mockMvc.perform(get("/api/cart/88").with(ApiSecurity.student(88L)).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.userId").value(88));
    }

    @Test
    void missingProductReturnsNotFound() throws Exception {
        when(cartService.addItem(7L, 99L, 1)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(post("/api/cart/7/items").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":99,"quantity":1}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.productId").value(99));
    }

    @Test
    void missingCartItemReturnsNotFound() throws Exception {
        when(cartService.updateItem(7L, 55L, 1)).thenThrow(new CartItemNotFoundException(55L));

        mockMvc.perform(put("/api/cart/7/items/55").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity":1}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.itemId").value(55));
    }

    @Test
    void invalidQuantityReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/cart/7/items").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":3,"quantity":0}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void serviceInvalidQuantityReturnsBadRequest() throws Exception {
        when(cartService.addItem(7L, 3L, 1)).thenThrow(new InvalidQuantityException());

        mockMvc.perform(post("/api/cart/7/items").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":3,"quantity":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity must be at least 1"));
    }

    private static CartResponse sampleCart() {
        return sampleCart(2);
    }

    private static CartResponse sampleCart(int quantity) {
        return new CartResponse(
                20L,
                7L,
                List.of(new CartItemResponse(11L, 3L, "Notebook", new BigDecimal("10.00"), quantity, 8))
        );
    }
}
