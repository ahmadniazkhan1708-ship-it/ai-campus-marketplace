package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.Order;
import com.campus.marketplace.domain.OrderStatus;
import com.campus.marketplace.domain.User;

import java.time.Instant;
import java.util.List;

public record AdminOrderResponse(
        Long id,
        OrderStatus status,
        String pickupPoint,
        String remark,
        boolean simulatedPaymentCompleted,
        List<OrderItemResponse> items,
        Instant createdAt,
        Instant updatedAt,
        Student student
) {

    public static AdminOrderResponse from(Order order) {
        return new AdminOrderResponse(
                order.getId(),
                order.getStatus(),
                order.getPickupPoint(),
                order.getRemark(),
                order.isSimulatedPaymentCompleted(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                Student.from(order.getUser())
        );
    }

    public record Student(Long id, String loginIdentifier, String displayName) {

        public static Student from(User user) {
            return new Student(user.getId(), user.getLoginIdentifier(), user.getDisplayName());
        }
    }
}
