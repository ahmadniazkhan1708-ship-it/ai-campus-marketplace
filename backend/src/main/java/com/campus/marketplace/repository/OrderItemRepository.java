package com.campus.marketplace.repository;

import com.campus.marketplace.domain.OrderItem;
import com.campus.marketplace.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
            select coalesce(sum(item.quantity), 0)
            from OrderItem item
            where item.product.id = :productId
              and item.order.status = :status
              and item.order.simulatedPaymentCompleted = false
            """)
    long sumQuantityByProductIdAndStatus(
            @Param("productId") Long productId,
            @Param("status") OrderStatus status
    );

    @Query("""
            select coalesce(sum(item.quantity), 0)
            from OrderItem item
            where item.product.id = :productId
              and item.order.status = :status
              and item.order.simulatedPaymentCompleted = false
              and item.order.id <> :excludedOrderId
            """)
    long sumQuantityByProductIdAndStatusExcludingOrder(
            @Param("productId") Long productId,
            @Param("status") OrderStatus status,
            @Param("excludedOrderId") Long excludedOrderId
    );
}
