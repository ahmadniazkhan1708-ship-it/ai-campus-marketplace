package com.campus.marketplace.web;

import com.campus.marketplace.order.OrderService;
import com.campus.marketplace.security.AuthenticatedUser;
import com.campus.marketplace.web.dto.CheckoutRequest;
import com.campus.marketplace.web.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/{userId}/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@PathVariable Long userId, @Valid @RequestBody CheckoutRequest request) {
        AuthenticatedUser.requireOwner(userId);
        return orderService.checkout(userId, request.pickupPoint(), request.remark());
    }

    @PostMapping("/{userId}/{orderId}/pay")
    public OrderResponse pay(@PathVariable Long userId, @PathVariable Long orderId) {
        AuthenticatedUser.requireOwner(userId);
        return orderService.pay(userId, orderId);
    }

    @GetMapping("/{userId}")
    public List<OrderResponse> listOrders(@PathVariable Long userId) {
        AuthenticatedUser.requireOwner(userId);
        return orderService.listOrders(userId);
    }

    @GetMapping("/{userId}/{orderId}")
    public OrderResponse getOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        AuthenticatedUser.requireOwner(userId);
        return orderService.getOrder(userId, orderId);
    }

    @PostMapping("/{userId}/{orderId}/cancel")
    public OrderResponse cancel(@PathVariable Long userId, @PathVariable Long orderId) {
        AuthenticatedUser.requireOwner(userId);
        return orderService.cancel(userId, orderId);
    }

    @PostMapping("/{userId}/{orderId}/receive")
    public OrderResponse receive(@PathVariable Long userId, @PathVariable Long orderId) {
        AuthenticatedUser.requireOwner(userId);
        return orderService.receive(userId, orderId);
    }
}
