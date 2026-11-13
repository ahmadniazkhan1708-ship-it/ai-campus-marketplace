package com.campus.marketplace.repository;

import com.campus.marketplace.domain.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select distinct o
            from Order o
            join fetch o.user
            left join fetch o.items item
            left join fetch item.product
            where o.user.id = :userId
            order by o.createdAt desc, o.id desc
            """)
    List<Order> findDetailedByUserId(@Param("userId") Long userId);

    @Query("""
            select distinct o
            from Order o
            join fetch o.user
            left join fetch o.items item
            left join fetch item.product
            where o.id = :orderId
            """)
    Optional<Order> findDetailedById(@Param("orderId") Long orderId);

    @Query("""
            select distinct o
            from Order o
            join fetch o.user
            left join fetch o.items item
            left join fetch item.product
            order by o.createdAt desc, o.id desc
            """)
    List<Order> findAllDetailed();
}
