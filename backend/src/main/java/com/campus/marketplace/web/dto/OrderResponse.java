package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.Order;
import com.campus.marketplace.domain.OrderStatus;

import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        OrderStatus status,
        String pickupPoint,
        String remark,
        boolean simulatedPaymentCompleted,
        List<OrderItemResponse> items,
        Instant createdAt,
        Instant updatedAt
) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getStatus(),
                order.getPickupPoint(),
                order.getRemark(),
                order.isSimulatedPaymentCompleted(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
