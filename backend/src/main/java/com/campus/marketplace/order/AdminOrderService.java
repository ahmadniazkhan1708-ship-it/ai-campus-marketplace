package com.campus.marketplace.order;

import com.campus.marketplace.domain.Order;
import com.campus.marketplace.domain.OrderStatus;
import com.campus.marketplace.repository.OrderRepository;
import com.campus.marketplace.web.dto.AdminOrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminOrderService {

    private final OrderRepository orderRepository;

    public AdminOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> listOrders() {
        return orderRepository.findAllDetailed().stream()
                .map(AdminOrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminOrderResponse getOrder(Long orderId) {
        return AdminOrderResponse.from(requireDetailed(orderId));
    }

    @Transactional
    public AdminOrderResponse markReadyForPickup(Long orderId, OrderStatus requestedStatus) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        if (requestedStatus != OrderStatus.READY_FOR_PICKUP
                || order.getStatus() != OrderStatus.CONFIRMED
                || !order.isSimulatedPaymentCompleted()) {
            throw new InvalidOrderStatusTransitionException(orderId);
        }
        order.setStatus(OrderStatus.READY_FOR_PICKUP);
        orderRepository.save(order);
        return AdminOrderResponse.from(requireDetailed(orderId));
    }

    private Order requireDetailed(Long orderId) {
        return orderRepository.findDetailedById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}
