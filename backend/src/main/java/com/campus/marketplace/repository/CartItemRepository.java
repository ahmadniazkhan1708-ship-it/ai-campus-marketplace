package com.campus.marketplace.repository;

import com.campus.marketplace.domain.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @EntityGraph(attributePaths = {"product", "cart", "cart.user"})
    Optional<CartItem> findByIdAndCart_User_Id(Long id, Long userId);
}
