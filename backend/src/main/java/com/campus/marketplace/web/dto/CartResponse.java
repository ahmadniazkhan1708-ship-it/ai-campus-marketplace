package com.campus.marketplace.web.dto;

import com.campus.marketplace.domain.Cart;

import java.util.List;

public record CartResponse(Long id, Long userId, List<CartItemResponse> items) {

    public static CartResponse from(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(CartItemResponse::from)
                .toList();
        return new CartResponse(cart.getId(), cart.getUser().getId(), items);
    }
}
