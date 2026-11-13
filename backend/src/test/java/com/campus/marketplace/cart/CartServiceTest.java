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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(cartRepository, cartItemRepository, userRepository, productRepository);
    }

    @Test
    void getCartCreatesEmptyCartWhenMissing() {
        User user = user(7L);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> {
            Cart cart = invocation.getArgument(0);
            setId(cart, 20L);
            return cart;
        });

        CartResponse response = cartService.getCart(7L);

        assertThat(response.id()).isEqualTo(20L);
        assertThat(response.userId()).isEqualTo(7L);
        assertThat(response.items()).isEmpty();
    }

    @Test
    void addProductCreatesLineWithoutChangingStock() {
        User user = user(7L);
        Product product = product(3L, "Notebook", 5);
        Cart cart = cart(20L, user);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdAndHiddenFalse(3L)).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.addItem(7L, 3L, 2);

        assertThat(response.items()).singleElement().satisfies(item -> {
            assertThat(item.productId()).isEqualTo(3L);
            assertThat(item.quantity()).isEqualTo(2);
            assertThat(item.productName()).isEqualTo("Notebook");
        });
        assertThat(product.getStock()).isEqualTo(5);
    }

    @Test
    void addingSameProductTwiceIncreasesQuantity() {
        User user = user(7L);
        Product product = product(3L, "Notebook", 8);
        Cart cart = cart(20L, user);
        CartItem existing = line(11L, cart, product, 2);
        cart.addItem(existing);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdAndHiddenFalse(3L)).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.addItem(7L, 3L, 1);

        assertThat(response.items()).singleElement().satisfies(item -> assertThat(item.quantity()).isEqualTo(3));
        assertThat(cart.getItems()).hasSize(1);
        assertThat(product.getStock()).isEqualTo(8);
    }

    @Test
    void updateQuantityReplacesExistingAmount() {
        User user = user(7L);
        Product product = product(3L, "Notebook", 8);
        Cart cart = cart(20L, user);
        CartItem existing = line(11L, cart, product, 2);
        cart.addItem(existing);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByIdAndCart_User_Id(11L, 7L)).thenReturn(Optional.of(existing));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));

        CartResponse response = cartService.updateItem(7L, 11L, 4);

        assertThat(existing.getQuantity()).isEqualTo(4);
        assertThat(response.items().getFirst().quantity()).isEqualTo(4);
        assertThat(product.getStock()).isEqualTo(8);
    }

    @Test
    void removeItemDeletesLine() {
        User user = user(7L);
        Product product = product(3L, "Notebook", 8);
        Cart cart = cart(20L, user);
        CartItem existing = line(11L, cart, product, 2);
        cart.addItem(existing);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.removeItem(7L, 11L);

        assertThat(response.items()).isEmpty();
        assertThat(cart.getItems()).isEmpty();
    }

    @Test
    void invalidQuantityIsRejected() {
        assertThatThrownBy(() -> cartService.addItem(7L, 3L, 0))
                .isInstanceOf(InvalidQuantityException.class);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void missingProductIsRejected() {
        User user = user(7L);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart(20L, user)));
        when(productRepository.findByIdAndHiddenFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addItem(7L, 99L, 1))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void missingUserIsRejected() {
        when(userRepository.findById(88L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.getCart(88L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void quantityAboveStockIsRejectedAndStockUnchanged() {
        User user = user(7L);
        Product product = product(3L, "Notebook", 2);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart(20L, user)));
        when(productRepository.findByIdAndHiddenFalse(3L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> cartService.addItem(7L, 3L, 5))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(product.getStock()).isEqualTo(2);
        verify(cartRepository, never()).save(any());
    }

    private static User user(Long id) {
        User user = new User();
        setId(user, id);
        user.setLoginIdentifier("student");
        return user;
    }

    private static Product product(Long id, String name, int stock) {
        Product product = new Product();
        setId(product, id);
        product.setName(name);
        product.setPrice(new BigDecimal("10.00"));
        product.setStock(stock);
        return product;
    }

    private static Cart cart(Long id, User user) {
        Cart cart = new Cart();
        setId(cart, id);
        cart.setUser(user);
        return cart;
    }

    private static CartItem line(Long id, Cart cart, Product product, int quantity) {
        CartItem item = new CartItem();
        setId(item, id);
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);
        return item;
    }

    private static void setId(Object entity, Long id) {
        try {
            var field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
