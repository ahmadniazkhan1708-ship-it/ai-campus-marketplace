package com.campus.marketplace.web;

import com.campus.marketplace.order.AdminOrderService;
import com.campus.marketplace.web.dto.AdminOrderResponse;
import com.campus.marketplace.web.dto.AdminOrderStatusRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    public AdminOrderController(AdminOrderService adminOrderService) {
        this.adminOrderService = adminOrderService;
    }

    @GetMapping
    public List<AdminOrderResponse> listOrders() {
        return adminOrderService.listOrders();
    }

    @GetMapping("/{orderId}")
    public AdminOrderResponse getOrder(@PathVariable Long orderId) {
        return adminOrderService.getOrder(orderId);
    }

    @PostMapping("/{orderId}/status")
    public AdminOrderResponse updateStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody AdminOrderStatusRequest request
    ) {
        return adminOrderService.markReadyForPickup(orderId, request.status());
    }
}
