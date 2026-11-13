package com.campus.marketplace.web;

import com.campus.marketplace.cart.CartService;
import com.campus.marketplace.security.AuthenticatedUser;
import com.campus.marketplace.web.dto.AddCartItemRequest;
import com.campus.marketplace.web.dto.CartResponse;
import com.campus.marketplace.web.dto.UpdateCartItemRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart/{userId}")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(@PathVariable Long userId) {
        AuthenticatedUser.requireOwner(userId);
        return cartService.getCart(userId);
    }

    @PostMapping("/items")
    public CartResponse addItem(
            @PathVariable Long userId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        AuthenticatedUser.requireOwner(userId);
        return cartService.addItem(userId, request.productId(), request.quantity());
    }

    @PutMapping("/items/{itemId}")
    public CartResponse updateItem(
            @PathVariable Long userId,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        AuthenticatedUser.requireOwner(userId);
        return cartService.updateItem(userId, itemId, request.quantity());
    }

    @DeleteMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(@PathVariable Long userId, @PathVariable Long itemId) {
        AuthenticatedUser.requireOwner(userId);
        cartService.removeItem(userId, itemId);
    }
}
