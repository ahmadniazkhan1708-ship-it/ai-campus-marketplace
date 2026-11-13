package com.campus.marketplace.repository;

import com.campus.marketplace.domain.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    @EntityGraph(attributePaths = {"items", "items.product", "user"})
    Optional<Cart> findByUser_Id(Long userId);
}
