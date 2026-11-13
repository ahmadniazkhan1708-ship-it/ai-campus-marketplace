package com.campus.marketplace.order;

import com.campus.marketplace.cart.InsufficientStockException;
import com.campus.marketplace.cart.UserNotFoundException;
import com.campus.marketplace.catalogue.ProductNotFoundException;
import com.campus.marketplace.domain.Cart;
import com.campus.marketplace.domain.CartItem;
import com.campus.marketplace.domain.Order;
import com.campus.marketplace.domain.OrderItem;
import com.campus.marketplace.domain.OrderStatus;
import com.campus.marketplace.domain.Product;
import com.campus.marketplace.domain.User;
import com.campus.marketplace.repository.CartRepository;
import com.campus.marketplace.repository.OrderItemRepository;
import com.campus.marketplace.repository.OrderRepository;
import com.campus.marketplace.repository.ProductRepository;
import com.campus.marketplace.repository.UserRepository;
import com.campus.marketplace.web.dto.OrderResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                orderRepository,
                orderItemRepository,
                cartRepository,
                productRepository,
                userRepository
        );
    }

    @Test
    void checkoutCreatesPendingOrderWithSnapshotsAndClearsCartItems() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Product snack = product(9L, "Campus Snack", "4.00", 6);
        Cart cart = cart(20L, user);
        cart.addItem(line(11L, snack, 1));
        cart.addItem(line(12L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(productRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(snack));
        when(orderItemRepository.sumQuantityByProductIdAndStatus(3L, OrderStatus.PENDING)).thenReturn(1L);
        when(orderItemRepository.sumQuantityByProductIdAndStatus(9L, OrderStatus.PENDING)).thenReturn(0L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            setId(saved, 40L);
            long itemId = 100L;
            for (var item : saved.getItems()) {
                setId(item, itemId++);
            }
            return saved;
        });

        OrderResponse response = orderService.checkout(7L, "  Campus Gate A  ", "  Call me  ");

        assertThat(response.id()).isEqualTo(40L);
        assertThat(response.userId()).isEqualTo(7L);
        assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(response.simulatedPaymentCompleted()).isFalse();
        assertThat(response.pickupPoint()).isEqualTo("Campus Gate A");
        assertThat(response.remark()).isEqualTo("Call me");
        assertThat(response.items()).extracting("productNameSnapshot", "unitPriceSnapshot", "quantity")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Campus Snack", new BigDecimal("4.00"), 1),
                        org.assertj.core.groups.Tuple.tuple("Campus Notebook", new BigDecimal("12.50"), 2)
                );
        assertThat(notebook.getStock()).isEqualTo(8);
        assertThat(snack.getStock()).isEqualTo(6);
        assertThat(cart.getId()).isEqualTo(20L);
        assertThat(cart.getItems()).isEmpty();

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());
        Order persisted = orderCaptor.getValue();
        assertThat(persisted.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(persisted.isSimulatedPaymentCompleted()).isFalse();
        assertThat(persisted.getItems()).hasSize(2);
        verify(cartRepository).save(cart);

        InOrder locks = inOrder(productRepository);
        locks.verify(productRepository).findByIdForUpdate(3L);
        locks.verify(productRepository).findByIdForUpdate(9L);
    }

    @Test
    void checkoutRejectsEmptyCartAndDoesNotCreateOrder() {
        User user = user(7L);
        Cart cart = cart(20L, user);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));

        assertThatThrownBy(() -> orderService.checkout(7L, "Campus Gate A", null))
                .isInstanceOf(EmptyCartException.class);
        verify(orderRepository, never()).save(any());
        verify(cartRepository, never()).save(any());
        assertThat(cart.getItems()).isEmpty();
    }

    @Test
    void checkoutRejectsMissingCart() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.checkout(7L, "Campus Gate A", null))
                .isInstanceOf(EmptyCartException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkoutRejectsMissingUser() {
        when(userRepository.findById(88L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.checkout(88L, "Campus Gate A", null))
                .isInstanceOf(UserNotFoundException.class);
        verify(cartRepository, never()).findByUser_Id(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkoutRejectsBlankPickupPoint() {
        assertThatThrownBy(() -> orderService.checkout(7L, "   ", "remark"))
                .isInstanceOf(InvalidCheckoutRequestException.class)
                .hasMessage("Pickup point is required");
        verify(userRepository, never()).findById(any());
    }

    @Test
    void checkoutRejectsHiddenProductAndLeavesCartUnchanged() {
        User user = user(7L);
        Product hidden = product(3L, "Hidden Notebook", "12.50", 8);
        hidden.setHidden(true);
        Cart cart = cart(20L, user);
        cart.addItem(line(12L, hidden, 1));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(hidden));

        assertThatThrownBy(() -> orderService.checkout(7L, "Campus Gate A", null))
                .isInstanceOf(ProductNotFoundException.class);
        assertThat(cart.getItems()).hasSize(1);
        assertThat(hidden.getStock()).isEqualTo(8);
        verify(orderRepository, never()).save(any());
        verify(cartRepository, never()).save(any());
    }

    @Test
    void existingPendingQuantityReducesAvailabilityAndLeavesCartUnchanged() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 5);
        Cart cart = cart(20L, user);
        cart.addItem(line(12L, notebook, 3));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(orderItemRepository.sumQuantityByProductIdAndStatus(3L, OrderStatus.PENDING)).thenReturn(3L);

        assertThatThrownBy(() -> orderService.checkout(7L, "Campus Gate A", null))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(notebook.getStock()).isEqualTo(5);
        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().getFirst().getQuantity()).isEqualTo(3);
        verify(orderRepository, never()).save(any());
        verify(cartRepository, never()).save(any());
    }

    @Test
    void checkoutAllowsQuantityThatFitsRemainingPendingStock() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 5);
        Cart cart = cart(20L, user);
        cart.addItem(line(12L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(orderItemRepository.sumQuantityByProductIdAndStatus(3L, OrderStatus.PENDING)).thenReturn(3L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.checkout(7L, "Campus Gate A", null);

        assertThat(response.items()).singleElement().satisfies(item -> assertThat(item.quantity()).isEqualTo(2));
        assertThat(notebook.getStock()).isEqualTo(5);
        assertThat(cart.getItems()).isEmpty();
    }

    @Test
    void payConfirmsOrderAndDeductsStockForEveryProduct() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Product snack = product(9L, "Campus Snack", "4.00", 6);
        Order order = pendingOrder(40L, user, "Campus Gate A");
        order.addItem(orderLine(100L, snack, 1));
        order.addItem(orderLine(101L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(productRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(snack));
        when(orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(3L, OrderStatus.PENDING, 40L))
                .thenReturn(1L);
        when(orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(9L, OrderStatus.PENDING, 40L))
                .thenReturn(0L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.pay(7L, 40L);

        assertThat(response.id()).isEqualTo(40L);
        assertThat(response.userId()).isEqualTo(7L);
        assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(response.simulatedPaymentCompleted()).isTrue();
        assertThat(notebook.getStock()).isEqualTo(6);
        assertThat(snack.getStock()).isEqualTo(5);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.isSimulatedPaymentCompleted()).isTrue();

        InOrder locks = inOrder(orderRepository, productRepository);
        locks.verify(orderRepository).findByIdForUpdate(40L);
        locks.verify(productRepository).findByIdForUpdate(3L);
        locks.verify(productRepository).findByIdForUpdate(9L);
        verify(orderRepository).save(order);
    }

    @Test
    void payRejectsUnknownUser() {
        when(userRepository.findById(88L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.pay(88L, 40L))
                .isInstanceOf(UserNotFoundException.class);
        verify(orderRepository, never()).findByIdForUpdate(any());
        verify(productRepository, never()).findByIdForUpdate(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void payRejectsMissingOrder() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.pay(7L, 40L))
                .isInstanceOf(OrderNotFoundException.class);
        verify(productRepository, never()).findByIdForUpdate(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void payRejectsOrderBelongingToAnotherUser() {
        User owner = user(8L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, owner, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.pay(7L, 40L))
                .isInstanceOf(OrderAccessDeniedException.class)
                .hasMessage("Order does not belong to this user");
        assertThat(notebook.getStock()).isEqualTo(8);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.isSimulatedPaymentCompleted()).isFalse();
        verify(productRepository, never()).findByIdForUpdate(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void payRejectsAlreadyConfirmedOrderWithoutChangingStock() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, user, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        order.setStatus(OrderStatus.CONFIRMED);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.pay(7L, 40L))
                .isInstanceOf(OrderNotPayableException.class)
                .hasMessage("Order is already confirmed");
        assertThat(notebook.getStock()).isEqualTo(8);
        assertThat(order.isSimulatedPaymentCompleted()).isFalse();
        verify(productRepository, never()).findByIdForUpdate(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void duplicatePaymentDoesNotDeductStockTwice() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, user, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(3L, OrderStatus.PENDING, 40L))
                .thenReturn(0L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.pay(7L, 40L);
        assertThat(notebook.getStock()).isEqualTo(6);

        assertThatThrownBy(() -> orderService.pay(7L, 40L))
                .isInstanceOf(OrderNotPayableException.class)
                .hasMessage("Order is already paid");
        assertThat(notebook.getStock()).isEqualTo(6);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.isSimulatedPaymentCompleted()).isTrue();
        verify(productRepository).findByIdForUpdate(3L);
    }

    @Test
    void payRejectsWhenOtherPendingReservationsLeaveTooLittleStock() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 5);
        Order order = pendingOrder(40L, user, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 3));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(3L, OrderStatus.PENDING, 40L))
                .thenReturn(3L);

        assertThatThrownBy(() -> orderService.pay(7L, 40L))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(notebook.getStock()).isEqualTo(5);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.isSimulatedPaymentCompleted()).isFalse();
        verify(orderRepository, never()).save(any());
    }

    @Test
    void failedPaymentLeavesEveryProductAndTheOrderUnchanged() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Product snack = product(9L, "Campus Snack", "4.00", 1);
        Order order = pendingOrder(40L, user, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        order.addItem(orderLine(100L, snack, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(productRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(snack));
        when(orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(3L, OrderStatus.PENDING, 40L))
                .thenReturn(0L);
        when(orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(9L, OrderStatus.PENDING, 40L))
                .thenReturn(0L);

        assertThatThrownBy(() -> orderService.pay(7L, 40L))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(notebook.getStock()).isEqualTo(8);
        assertThat(snack.getStock()).isEqualTo(1);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.isSimulatedPaymentCompleted()).isFalse();
        verify(orderRepository, never()).save(any());
    }

    @Test
    void payDeductsWhenQuantityFitsBesidesOtherPendingReservations() {
        User user = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 5);
        Order order = pendingOrder(40L, user, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(3L, OrderStatus.PENDING, 40L))
                .thenReturn(3L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.pay(7L, 40L);

        assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(response.simulatedPaymentCompleted()).isTrue();
        assertThat(notebook.getStock()).isEqualTo(3);
    }

    @Test
    void listReturnsThatStudentsOrdersWithSnapshotsNewestFirst() {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Product snack = product(9L, "Campus Snack", "4.00", 6);
        Order newer = pendingOrder(40L, student, "Campus Gate A");
        newer.setRemark("Call me");
        newer.addItem(orderLine(101L, notebook, 2));
        setField(newer, "createdAt", Instant.parse("2026-11-13T08:00:00Z"));
        setField(newer, "updatedAt", Instant.parse("2026-11-13T08:05:00Z"));
        Order older = pendingOrder(39L, student, "Library");
        older.addItem(orderLine(100L, snack, 1));
        setField(older, "createdAt", Instant.parse("2026-11-12T08:00:00Z"));
        setField(older, "updatedAt", Instant.parse("2026-11-12T08:00:00Z"));
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findDetailedByUserId(7L)).thenReturn(List.of(newer, older));

        List<OrderResponse> responses = orderService.listOrders(7L);

        assertThat(responses).extracting(OrderResponse::id).containsExactly(40L, 39L);
        assertThat(responses).extracting(OrderResponse::userId).containsOnly(7L);
        assertThat(responses.getFirst().items()).extracting("productNameSnapshot", "unitPriceSnapshot", "quantity")
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Campus Notebook", new BigDecimal("12.50"), 2));
        assertThat(responses.get(1).items()).extracting("productNameSnapshot", "unitPriceSnapshot")
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Campus Snack", new BigDecimal("4.00")));
        assertThat(responses.getFirst().createdAt()).isEqualTo(Instant.parse("2026-11-13T08:00:00Z"));
        assertThat(responses.getFirst().updatedAt()).isEqualTo(Instant.parse("2026-11-13T08:05:00Z"));
        verify(orderRepository).findDetailedByUserId(7L);
        verify(orderRepository, never()).findDetailedByUserId(8L);
    }

    @Test
    void listReturnsEmptyArrayWhenTheStudentHasNoOrders() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(orderRepository.findDetailedByUserId(7L)).thenReturn(List.of());

        assertThat(orderService.listOrders(7L)).isEmpty();
    }

    @Test
    void listRejectsUnknownUser() {
        when(userRepository.findById(88L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.listOrders(88L))
                .isInstanceOf(UserNotFoundException.class);
        verify(orderRepository, never()).findDetailedByUserId(any());
    }

    @Test
    void getReturnsTheOwnersOrderWithSnapshots() {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, student, "Campus Gate A");
        order.setRemark("Call me");
        order.addItem(orderLine(101L, notebook, 2));
        setField(order, "createdAt", Instant.parse("2026-11-13T08:00:00Z"));
        setField(order, "updatedAt", Instant.parse("2026-11-13T08:00:00Z"));
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findDetailedById(40L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrder(7L, 40L);

        assertThat(response.id()).isEqualTo(40L);
        assertThat(response.userId()).isEqualTo(7L);
        assertThat(response.pickupPoint()).isEqualTo("Campus Gate A");
        assertThat(response.remark()).isEqualTo("Call me");
        assertThat(response.simulatedPaymentCompleted()).isFalse();
        assertThat(response.items()).singleElement().satisfies(item -> {
            assertThat(item.productNameSnapshot()).isEqualTo("Campus Notebook");
            assertThat(item.unitPriceSnapshot()).isEqualTo(new BigDecimal("12.50"));
            assertThat(item.quantity()).isEqualTo(2);
        });
    }

    @Test
    void getRejectsUnknownUser() {
        when(userRepository.findById(88L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(88L, 40L))
                .isInstanceOf(UserNotFoundException.class);
        verify(orderRepository, never()).findDetailedById(any());
    }

    @Test
    void getRejectsMissingOrder() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(orderRepository.findDetailedById(40L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(7L, 40L))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void getRejectsOrderBelongingToAnotherUser() {
        Order order = pendingOrder(40L, user(8L), "Campus Gate A");
        order.addItem(orderLine(101L, product(3L, "Campus Notebook", "12.50", 8), 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(orderRepository.findDetailedById(40L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.getOrder(7L, 40L))
                .isInstanceOf(OrderAccessDeniedException.class)
                .hasMessage("Order does not belong to this user");
    }

    @Test
    void cancelMarksPendingOrderCancelledWithoutChangingStockOrItems() {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, student, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.cancel(7L, 40L);

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(response.simulatedPaymentCompleted()).isFalse();
        assertThat(response.items()).singleElement().satisfies(item -> {
            assertThat(item.productNameSnapshot()).isEqualTo("Campus Notebook");
            assertThat(item.quantity()).isEqualTo(2);
        });
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.isSimulatedPaymentCompleted()).isFalse();
        assertThat(order.getItems()).hasSize(1);
        assertThat(notebook.getStock()).isEqualTo(8);
        verify(productRepository, never()).findByIdForUpdate(any());
        verify(orderRepository).save(order);
    }

    @Test
    void cancelRejectsConfirmedOrderWithoutChangingStock() {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, student, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        order.setStatus(OrderStatus.CONFIRMED);
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancel(7L, 40L))
                .isInstanceOf(OrderNotPayableException.class)
                .hasMessage("Order is already confirmed");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(notebook.getStock()).isEqualTo(8);
        assertThat(order.getItems()).hasSize(1);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancelRejectsAlreadyPaidOrderWithoutChangingStock() {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, student, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        order.setStatus(OrderStatus.CONFIRMED);
        order.setSimulatedPaymentCompleted(true);
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancel(7L, 40L))
                .isInstanceOf(OrderNotPayableException.class)
                .hasMessage("Order is already paid");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.isSimulatedPaymentCompleted()).isTrue();
        assertThat(notebook.getStock()).isEqualTo(8);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancelRejectsOrderBelongingToAnotherUser() {
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, user(8L), "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancel(7L, 40L))
                .isInstanceOf(OrderAccessDeniedException.class);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(notebook.getStock()).isEqualTo(8);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void paymentAndCancellationCannotBothSucceed() {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, student, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.cancel(7L, 40L);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(notebook.getStock()).isEqualTo(8);

        assertThatThrownBy(() -> orderService.pay(7L, 40L))
                .isInstanceOf(OrderNotPayableException.class)
                .hasMessage("Order is not pending");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.isSimulatedPaymentCompleted()).isFalse();
        assertThat(notebook.getStock()).isEqualTo(8);
        verify(productRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void paidOrderCannotThenBeCancelled() {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = pendingOrder(40L, student, "Campus Gate A");
        order.addItem(orderLine(101L, notebook, 2));
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(notebook));
        when(orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(3L, OrderStatus.PENDING, 40L))
                .thenReturn(0L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.pay(7L, 40L);
        assertThat(notebook.getStock()).isEqualTo(6);

        assertThatThrownBy(() -> orderService.cancel(7L, 40L))
                .isInstanceOf(OrderNotPayableException.class)
                .hasMessage("Order is already paid");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.isSimulatedPaymentCompleted()).isTrue();
        assertThat(notebook.getStock()).isEqualTo(6);
        assertThat(order.getItems()).hasSize(1);
    }

    @Test
    void receiveMarksReadyOrderCompletedWithoutChangingStockPaymentItemsOrOwner() {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = readyOrder(student, notebook);
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.receive(7L, 40L);

        assertThat(response.status()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(response.userId()).isEqualTo(7L);
        assertThat(response.simulatedPaymentCompleted()).isTrue();
        assertThat(response.items()).singleElement().satisfies(item -> {
            assertThat(item.productNameSnapshot()).isEqualTo("Campus Notebook");
            assertThat(item.unitPriceSnapshot()).isEqualTo(new BigDecimal("12.50"));
            assertThat(item.quantity()).isEqualTo(2);
        });
        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(order.isSimulatedPaymentCompleted()).isTrue();
        assertThat(order.getUser()).isSameAs(student);
        assertThat(order.getItems()).hasSize(1);
        assertThat(notebook.getStock()).isEqualTo(8);
        verify(productRepository, never()).findByIdForUpdate(any());
        verify(orderRepository).save(order);
    }

    @Test
    void receiveRejectsOrderBelongingToAnotherUser() {
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = readyOrder(user(8L), notebook);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.receive(7L, 40L))
                .isInstanceOf(OrderAccessDeniedException.class)
                .hasMessage("Order does not belong to this user");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.READY_FOR_PICKUP);
        assertThat(order.getUser().getId()).isEqualTo(8L);
        assertThat(notebook.getStock()).isEqualTo(8);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void receiveRejectsPendingOrder() {
        assertReceiveRejected(OrderStatus.PENDING, false);
    }

    @Test
    void receiveRejectsConfirmedOrder() {
        assertReceiveRejected(OrderStatus.CONFIRMED, true);
    }

    @Test
    void receiveRejectsCancelledOrder() {
        assertReceiveRejected(OrderStatus.CANCELLED, false);
    }

    @Test
    void receiveRejectsAlreadyCompletedOrder() {
        assertReceiveRejected(OrderStatus.COMPLETED, true);
    }

    @Test
    void receiveRejectsMissingOrder() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(7L)));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.receive(7L, 40L))
                .isInstanceOf(OrderNotFoundException.class)
                .extracting("orderId")
                .isEqualTo(40L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void receiveRejectsMissingUser() {
        when(userRepository.findById(88L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.receive(88L, 40L))
                .isInstanceOf(UserNotFoundException.class);
        verify(orderRepository, never()).findByIdForUpdate(any());
    }

    private void assertReceiveRejected(OrderStatus status, boolean paid) {
        User student = user(7L);
        Product notebook = product(3L, "Campus Notebook", "12.50", 8);
        Order order = readyOrder(student, notebook);
        order.setStatus(status);
        order.setSimulatedPaymentCompleted(paid);
        when(userRepository.findById(7L)).thenReturn(Optional.of(student));
        when(orderRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.receive(7L, 40L))
                .isInstanceOf(OrderNotPayableException.class)
                .hasMessage("Order cannot be marked received");
        assertThat(order.getStatus()).isEqualTo(status);
        assertThat(order.isSimulatedPaymentCompleted()).isEqualTo(paid);
        assertThat(order.getItems()).singleElement().satisfies(item ->
                assertThat(item.getProductNameSnapshot()).isEqualTo("Campus Notebook"));
        assertThat(order.getUser()).isSameAs(student);
        assertThat(notebook.getStock()).isEqualTo(8);
        verify(orderRepository, never()).save(any());
    }

    private static Order readyOrder(User owner, Product product) {
        Order order = pendingOrder(40L, owner, "Campus Gate A");
        order.setStatus(OrderStatus.READY_FOR_PICKUP);
        order.setSimulatedPaymentCompleted(true);
        order.addItem(orderLine(101L, product, 2));
        return order;
    }

    private static User user(Long id) {
        User user = new User();
        setId(user, id);
        user.setLoginIdentifier("student");
        return user;
    }

    private static Product product(Long id, String name, String price, int stock) {
        Product product = new Product();
        setId(product, id);
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        return product;
    }

    private static Cart cart(Long id, User user) {
        Cart cart = new Cart();
        setId(cart, id);
        cart.setUser(user);
        return cart;
    }

    private static Order pendingOrder(Long id, User user, String pickupPoint) {
        Order order = new Order();
        setId(order, id);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setPickupPoint(pickupPoint);
        order.setSimulatedPaymentCompleted(false);
        return order;
    }

    private static OrderItem orderLine(Long id, Product product, int quantity) {
        OrderItem item = new OrderItem();
        setId(item, id);
        item.setProduct(product);
        item.setProductNameSnapshot(product.getName());
        item.setUnitPriceSnapshot(product.getPrice());
        item.setQuantity(quantity);
        return item;
    }

    private static CartItem line(Long id, Product product, int quantity) {
        CartItem item = new CartItem();
        setId(item, id);
        item.setProduct(product);
        item.setQuantity(quantity);
        return item;
    }

    private static void setId(Object entity, Long id) {
        setField(entity, "id", id);
    }

    private static void setField(Object entity, String name, Object value) {
        try {
            var field = entity.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.set(entity, value);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
