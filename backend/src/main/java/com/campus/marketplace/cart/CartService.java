package com.campus.marketplace.cart;

import com.campus.marketplace.catalogue.ProductNotFoundException;
import com.campus.marketplace.domain.Cart;
import com.campus.marketplace.domain.CartItem;
import com.campus.marketplace.domain.Product;
import com.campus.marketplace.domain.User;
import com.campus.marketplace.repository.CartItemRepository;
import com.campus.marketplace.repository.CartRepository;
import com.campus.marketplace.repository.ProductRepository;
import com.campus.marketplace.repository.UserRepository;
import com.campus.marketplace.web.dto.CartResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CartResponse getCart(Long userId) {
        return CartResponse.from(getOrCreateCart(userId));
    }

    @Transactional
    public CartResponse addItem(Long userId, Long productId, Integer quantity) {
        requireQuantity(quantity);
        Cart cart = getOrCreateCart(userId);
        Product product = requireVisibleProduct(productId);

        CartItem existing = findItemForProduct(cart, productId);
        int newQuantity = existing == null ? quantity : existing.getQuantity() + quantity;
        requireAvailableStock(product, newQuantity);

        if (existing == null) {
            CartItem item = new CartItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            cart.addItem(item);
        } else {
            existing.setQuantity(newQuantity);
        }

        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItem(Long userId, Long itemId, Integer quantity) {
        requireQuantity(quantity);
        requireUser(userId);
        CartItem item = cartItemRepository.findByIdAndCart_User_Id(itemId, userId)
                .orElseThrow(() -> new CartItemNotFoundException(itemId));
        requireAvailableStock(item.getProduct(), quantity);
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return CartResponse.from(getOrCreateCart(userId));
    }

    @Transactional
    public CartResponse removeItem(Long userId, Long itemId) {
        requireUser(userId);
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(line -> itemId.equals(line.getId()))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(itemId));
        cart.removeItem(item);
        return CartResponse.from(cartRepository.save(cart));
    }

    private Cart getOrCreateCart(Long userId) {
        User user = requireUser(userId);
        return cartRepository.findByUser_Id(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }

    private Product requireVisibleProduct(Long productId) {
        return productRepository.findByIdAndHiddenFalse(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    private static CartItem findItemForProduct(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> productId.equals(item.getProduct().getId()))
                .findFirst()
                .orElse(null);
    }

    private static void requireQuantity(Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new InvalidQuantityException();
        }
    }

    private static void requireAvailableStock(Product product, int requestedQuantity) {
        int available = product.getStock();
        if (requestedQuantity > available) {
            throw new InsufficientStockException(product.getId(), available, requestedQuantity);
        }
    }
}
