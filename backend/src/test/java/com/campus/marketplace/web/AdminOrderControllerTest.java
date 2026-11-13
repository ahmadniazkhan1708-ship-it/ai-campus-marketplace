package com.campus.marketplace.web;

import com.campus.marketplace.domain.OrderStatus;
import com.campus.marketplace.order.AdminOrderService;
import com.campus.marketplace.order.InvalidOrderStatusTransitionException;
import com.campus.marketplace.order.OrderNotFoundException;
import com.campus.marketplace.security.SecurityConfig;
import com.campus.marketplace.web.dto.AdminOrderResponse;
import com.campus.marketplace.web.dto.OrderItemResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminOrderController.class)
@Import({SecurityConfig.class, RestExceptionHandler.class})
class AdminOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminOrderService adminOrderService;

    @Test
    void guestReceivesUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication required"));
        mockMvc.perform(get("/api/admin/orders/20").with(ApiSecurity.csrf()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/orders/20/status")
                        .with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readyJson()))
                .andExpect(status().isUnauthorized());
        verify(adminOrderService, never()).listOrders();
        verify(adminOrderService, never()).getOrder(any());
        verify(adminOrderService, never()).markReadyForPickup(any(), any());
    }

    @Test
    void studentReceivesForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/orders").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/orders/20").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/orders/20/status")
                        .with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readyJson()))
                .andExpect(status().isForbidden());
        verify(adminOrderService, never()).listOrders();
        verify(adminOrderService, never()).getOrder(any());
        verify(adminOrderService, never()).markReadyForPickup(any(), any());
    }

    @Test
    void administratorSeesAnEmptyOrderList() throws Exception {
        when(adminOrderService.listOrders()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/orders").with(ApiSecurity.administrator(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void administratorCanViewOrderDetailsWithoutAPassword() throws Exception {
        when(adminOrderService.getOrder(20L)).thenReturn(sample(OrderStatus.CONFIRMED));

        mockMvc.perform(get("/api/admin/orders/20").with(ApiSecurity.administrator(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.pickupPoint").value("Gate A"))
                .andExpect(jsonPath("$.simulatedPaymentCompleted").value(true))
                .andExpect(jsonPath("$.student.loginIdentifier").value("ada"))
                .andExpect(jsonPath("$.student.displayName").value("Ada"))
                .andExpect(jsonPath("$.items[0].productNameSnapshot").value("Notebook snapshot"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.student.passwordHash").doesNotExist());
    }

    @Test
    void missingOrderReturnsNotFound() throws Exception {
        when(adminOrderService.getOrder(44L)).thenThrow(new OrderNotFoundException(44L));

        mockMvc.perform(get("/api/admin/orders/44").with(ApiSecurity.administrator(1L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order not found"))
                .andExpect(jsonPath("$.orderId").value(44));
    }

    @Test
    void administratorCanMarkAConfirmedOrderReadyForPickup() throws Exception {
        when(adminOrderService.markReadyForPickup(eq(20L), eq(OrderStatus.READY_FOR_PICKUP)))
                .thenReturn(sample(OrderStatus.READY_FOR_PICKUP));

        mockMvc.perform(post("/api/admin/orders/20/status")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readyJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY_FOR_PICKUP"))
                .andExpect(jsonPath("$.simulatedPaymentCompleted").value(true));
    }

    @Test
    void rejectedStatusUpdateDoesNotCallASuccessfulChange() throws Exception {
        when(adminOrderService.markReadyForPickup(eq(20L), eq(OrderStatus.COMPLETED)))
                .thenThrow(new InvalidOrderStatusTransitionException(20L));

        mockMvc.perform(post("/api/admin/orders/20/status")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Order cannot be marked ready for pickup"));
    }

    @Test
    void invalidStatusBodyIsRejected() throws Exception {
        mockMvc.perform(post("/api/admin/orders/20/status")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHIPPED\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/admin/orders/20/status")
                        .with(ApiSecurity.administrator(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
        verify(adminOrderService, never()).markReadyForPickup(any(), any());
    }

    @Test
    void statusUpdateRequiresAValidCsrfToken() throws Exception {
        mockMvc.perform(post("/api/admin/orders/20/status")
                        .with(ApiSecurity.administratorWithoutCsrf(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readyJson()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("CSRF")));
        mockMvc.perform(post("/api/admin/orders/20/status")
                        .with(ApiSecurity.administratorWithoutCsrf(1L))
                        .with(ApiSecurity.invalidCsrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readyJson()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("CSRF")));
        verify(adminOrderService, never()).markReadyForPickup(any(), any());
    }

    private static String readyJson() {
        return "{\"status\":\"READY_FOR_PICKUP\"}";
    }

    private static AdminOrderResponse sample(OrderStatus status) {
        return new AdminOrderResponse(
                20L,
                status,
                "Gate A",
                "leave at desk",
                true,
                List.of(new OrderItemResponse(9L, 3L, "Notebook snapshot", new BigDecimal("10.00"), 2)),
                Instant.parse("2026-11-13T00:00:00Z"),
                Instant.parse("2026-11-13T01:00:00Z"),
                new AdminOrderResponse.Student(2L, "ada", "Ada")
        );
    }
}
