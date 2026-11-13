package com.campus.marketplace.web;

import com.campus.marketplace.cart.InsufficientStockException;
import com.campus.marketplace.cart.UserNotFoundException;
import com.campus.marketplace.domain.OrderStatus;
import com.campus.marketplace.order.EmptyCartException;
import com.campus.marketplace.order.OrderAccessDeniedException;
import com.campus.marketplace.order.OrderNotFoundException;
import com.campus.marketplace.order.OrderNotPayableException;
import com.campus.marketplace.order.OrderService;
import com.campus.marketplace.security.SecurityConfig;
import com.campus.marketplace.web.dto.OrderItemResponse;
import com.campus.marketplace.web.dto.OrderResponse;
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

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class)
@Import({SecurityConfig.class, RestExceptionHandler.class})
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void checkoutReturnsCreatedOrder() throws Exception {
        when(orderService.checkout(7L, "Campus Gate A", "Please contact me when ready"))
                .thenReturn(sampleOrder());

        mockMvc.perform(post("/api/orders/7/checkout").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A","remark":"Please contact me when ready"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(40))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.simulatedPaymentCompleted").value(false))
                .andExpect(jsonPath("$.pickupPoint").value("Campus Gate A"))
                .andExpect(jsonPath("$.items[0].productNameSnapshot").value("Campus Notebook"))
                .andExpect(jsonPath("$.items[0].unitPriceSnapshot").value(12.50))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void checkoutRejectsEmptyCart() throws Exception {
        when(orderService.checkout(7L, "Campus Gate A", null)).thenThrow(new EmptyCartException());

        mockMvc.perform(post("/api/orders/7/checkout").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cart is empty"));
    }

    @Test
    void checkoutRejectsMissingUser() throws Exception {
        when(orderService.checkout(88L, "Campus Gate A", null)).thenThrow(new UserNotFoundException(88L));

        mockMvc.perform(post("/api/orders/88/checkout").with(ApiSecurity.student(88L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.userId").value(88));
    }

    @Test
    void checkoutRejectsMissingPickupPoint() throws Exception {
        mockMvc.perform(post("/api/orders/7/checkout").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"remark":"Please contact me when ready"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void checkoutRejectsInsufficientStock() throws Exception {
        when(orderService.checkout(7L, "Campus Gate A", null))
                .thenThrow(new InsufficientStockException(3L, 2, 3));

        mockMvc.perform(post("/api/orders/7/checkout").with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity exceeds available stock"))
                .andExpect(jsonPath("$.productId").value(3))
                .andExpect(jsonPath("$.available").value(2))
                .andExpect(jsonPath("$.requested").value(3));
    }

    @Test
    void payReturnsConfirmedOrder() throws Exception {
        when(orderService.pay(7L, 40L)).thenReturn(paidOrder());

        mockMvc.perform(post("/api/orders/7/40/pay").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(40))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.simulatedPaymentCompleted").value(true))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void payRejectsUnknownUser() throws Exception {
        when(orderService.pay(88L, 40L)).thenThrow(new UserNotFoundException(88L));

        mockMvc.perform(post("/api/orders/88/40/pay").with(ApiSecurity.student(88L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.userId").value(88));
    }

    @Test
    void payRejectsMissingOrder() throws Exception {
        when(orderService.pay(7L, 40L)).thenThrow(new OrderNotFoundException(40L));

        mockMvc.perform(post("/api/orders/7/40/pay").with(ApiSecurity.student(7L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order not found"))
                .andExpect(jsonPath("$.orderId").value(40));
    }

    @Test
    void payRejectsOrderBelongingToAnotherUser() throws Exception {
        when(orderService.pay(7L, 40L)).thenThrow(new OrderAccessDeniedException(40L, 7L));

        mockMvc.perform(post("/api/orders/7/40/pay").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Order does not belong to this user"))
                .andExpect(jsonPath("$.orderId").value(40))
                .andExpect(jsonPath("$.userId").value(7));
    }

    @Test
    void payRejectsAlreadyConfirmedOrder() throws Exception {
        when(orderService.pay(7L, 40L)).thenThrow(new OrderNotPayableException(40L, "Order is already confirmed"));

        mockMvc.perform(post("/api/orders/7/40/pay").with(ApiSecurity.student(7L)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Order is already confirmed"))
                .andExpect(jsonPath("$.orderId").value(40));
    }

    @Test
    void payRejectsInsufficientStock() throws Exception {
        when(orderService.pay(7L, 40L)).thenThrow(new InsufficientStockException(3L, 2, 3));

        mockMvc.perform(post("/api/orders/7/40/pay").with(ApiSecurity.student(7L)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity exceeds available stock"))
                .andExpect(jsonPath("$.productId").value(3))
                .andExpect(jsonPath("$.available").value(2))
                .andExpect(jsonPath("$.requested").value(3));
    }

    @Test
    void listReturnsOnlyTheStudentsOrdersNewestFirst() throws Exception {
        when(orderService.listOrders(7L)).thenReturn(List.of(sampleOrder(), olderOrder()));

        mockMvc.perform(get("/api/orders/7").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(40))
                .andExpect(jsonPath("$[0].userId").value(7))
                .andExpect(jsonPath("$[0].items[0].productNameSnapshot").value("Campus Notebook"))
                .andExpect(jsonPath("$[0].items[0].unitPriceSnapshot").value(12.50))
                .andExpect(jsonPath("$[0].createdAt").value("2026-11-13T08:00:00Z"))
                .andExpect(jsonPath("$[1].id").value(39))
                .andExpect(jsonPath("$[1].createdAt").value("2026-11-12T08:00:00Z"));
    }

    @Test
    void listReturnsEmptyArrayWhenTheStudentHasNoOrders() throws Exception {
        when(orderService.listOrders(7L)).thenReturn(List.of());

        mockMvc.perform(get("/api/orders/7").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void listRejectsUnknownUser() throws Exception {
        when(orderService.listOrders(88L)).thenThrow(new UserNotFoundException(88L));

        mockMvc.perform(get("/api/orders/88").with(ApiSecurity.student(88L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.userId").value(88));
    }

    @Test
    void getReturnsTheOwnersOrder() throws Exception {
        when(orderService.getOrder(7L, 40L)).thenReturn(sampleOrder());

        mockMvc.perform(get("/api/orders/7/40").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(40))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.items[0].productNameSnapshot").value("Campus Notebook"))
                .andExpect(jsonPath("$.items[0].unitPriceSnapshot").value(12.50));
    }

    @Test
    void getRejectsUnknownUser() throws Exception {
        when(orderService.getOrder(88L, 40L)).thenThrow(new UserNotFoundException(88L));

        mockMvc.perform(get("/api/orders/88/40").with(ApiSecurity.student(88L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.userId").value(88));
    }

    @Test
    void getRejectsMissingOrder() throws Exception {
        when(orderService.getOrder(7L, 40L)).thenThrow(new OrderNotFoundException(40L));

        mockMvc.perform(get("/api/orders/7/40").with(ApiSecurity.student(7L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.orderId").value(40));
    }

    @Test
    void getRejectsAnotherUsersOrder() throws Exception {
        when(orderService.getOrder(7L, 40L)).thenThrow(new OrderAccessDeniedException(40L, 7L));

        mockMvc.perform(get("/api/orders/7/40").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Order does not belong to this user"))
                .andExpect(jsonPath("$.orderId").value(40));
    }

    @Test
    void cancelReturnsCancelledOrder() throws Exception {
        when(orderService.cancel(7L, 40L)).thenReturn(cancelledOrder());

        mockMvc.perform(post("/api/orders/7/40/cancel").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.simulatedPaymentCompleted").value(false))
                .andExpect(jsonPath("$.items[0].productNameSnapshot").value("Campus Notebook"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void cancelRejectsConfirmedOrder() throws Exception {
        when(orderService.cancel(7L, 40L)).thenThrow(new OrderNotPayableException(40L, "Order is already confirmed"));

        mockMvc.perform(post("/api/orders/7/40/cancel").with(ApiSecurity.student(7L)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Order is already confirmed"));
    }

    @Test
    void cancelRejectsAlreadyPaidOrder() throws Exception {
        when(orderService.cancel(7L, 40L)).thenThrow(new OrderNotPayableException(40L, "Order is already paid"));

        mockMvc.perform(post("/api/orders/7/40/cancel").with(ApiSecurity.student(7L)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Order is already paid"));
    }

    @Test
    void cancelRejectsAnotherUsersOrder() throws Exception {
        when(orderService.cancel(7L, 40L)).thenThrow(new OrderAccessDeniedException(40L, 7L));

        mockMvc.perform(post("/api/orders/7/40/cancel").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Order does not belong to this user"));
    }

    @Test
    void receiveReturnsCompletedOrder() throws Exception {
        when(orderService.receive(7L, 40L)).thenReturn(receivedOrder());

        mockMvc.perform(post("/api/orders/7/40/receive").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.simulatedPaymentCompleted").value(true))
                .andExpect(jsonPath("$.items[0].productNameSnapshot").value("Campus Notebook"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void receiveRejectsAnotherStudent() throws Exception {
        mockMvc.perform(post("/api/orders/7/40/receive").with(ApiSecurity.student(8L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You cannot access another user's resources"));
        verify(orderService, never()).receive(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());

        when(orderService.receive(7L, 40L)).thenThrow(new OrderAccessDeniedException(40L, 7L));
        mockMvc.perform(post("/api/orders/7/40/receive").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Order does not belong to this user"));
    }

    @Test
    void guestCannotConfirmReceipt() throws Exception {
        mockMvc.perform(post("/api/orders/7/40/receive").with(ApiSecurity.csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication required"));
        verify(orderService, never()).receive(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void receiveRequiresAValidCsrfToken() throws Exception {
        mockMvc.perform(post("/api/orders/7/40/receive").with(ApiSecurity.studentWithoutCsrf(7L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("CSRF")));
        mockMvc.perform(post("/api/orders/7/40/receive")
                        .with(ApiSecurity.studentWithoutCsrf(7L))
                        .with(ApiSecurity.invalidCsrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("CSRF")));
        verify(orderService, never()).receive(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void receiveRejectsOrdersThatAreNotReadyForPickup() throws Exception {
        when(orderService.receive(7L, 40L)).thenThrow(new OrderNotPayableException(40L, "Order cannot be marked received"));

        mockMvc.perform(post("/api/orders/7/40/receive").with(ApiSecurity.student(7L)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Order cannot be marked received"))
                .andExpect(jsonPath("$.orderId").value(40));
    }

    @Test
    void receiveRejectsMissingOrder() throws Exception {
        when(orderService.receive(7L, 40L)).thenThrow(new OrderNotFoundException(40L));

        mockMvc.perform(post("/api/orders/7/40/receive").with(ApiSecurity.student(7L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order not found"))
                .andExpect(jsonPath("$.orderId").value(40));
    }

    private static OrderResponse paidOrder() {
        return new OrderResponse(
                40L,
                7L,
                OrderStatus.CONFIRMED,
                "Campus Gate A",
                "Please contact me when ready",
                true,
                List.of(new OrderItemResponse(100L, 3L, "Campus Notebook", new BigDecimal("12.50"), 2)),
                Instant.parse("2026-11-13T08:00:00Z"),
                Instant.parse("2026-11-13T08:05:00Z")
        );
    }

    private static OrderResponse sampleOrder() {
        return new OrderResponse(
                40L,
                7L,
                OrderStatus.PENDING,
                "Campus Gate A",
                "Please contact me when ready",
                false,
                List.of(new OrderItemResponse(100L, 3L, "Campus Notebook", new BigDecimal("12.50"), 2)),
                Instant.parse("2026-11-13T08:00:00Z"),
                Instant.parse("2026-11-13T08:00:00Z")
        );
    }

    private static OrderResponse olderOrder() {
        return new OrderResponse(
                39L,
                7L,
                OrderStatus.CONFIRMED,
                "Library",
                null,
                true,
                List.of(new OrderItemResponse(99L, 9L, "Campus Snack", new BigDecimal("4.00"), 1)),
                Instant.parse("2026-11-12T08:00:00Z"),
                Instant.parse("2026-11-12T09:00:00Z")
        );
    }

    private static OrderResponse cancelledOrder() {
        return new OrderResponse(
                40L,
                7L,
                OrderStatus.CANCELLED,
                "Campus Gate A",
                "Please contact me when ready",
                false,
                List.of(new OrderItemResponse(100L, 3L, "Campus Notebook", new BigDecimal("12.50"), 2)),
                Instant.parse("2026-11-13T08:00:00Z"),
                Instant.parse("2026-11-13T08:10:00Z")
        );
    }

    private static OrderResponse receivedOrder() {
        return new OrderResponse(
                40L,
                7L,
                OrderStatus.COMPLETED,
                "Campus Gate A",
                "Please contact me when ready",
                true,
                List.of(new OrderItemResponse(100L, 3L, "Campus Notebook", new BigDecimal("12.50"), 2)),
                Instant.parse("2026-11-13T08:00:00Z"),
                Instant.parse("2026-11-13T09:00:00Z")
        );
    }
}
