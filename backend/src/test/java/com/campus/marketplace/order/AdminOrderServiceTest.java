package com.campus.marketplace.order;

import com.campus.marketplace.domain.Order;
import com.campus.marketplace.domain.OrderItem;
import com.campus.marketplace.domain.OrderStatus;
import com.campus.marketplace.domain.Product;
import com.campus.marketplace.domain.User;
import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.repository.OrderRepository;
import com.campus.marketplace.web.dto.AdminOrderResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminOrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    private AdminOrderService adminOrderService;

    @BeforeEach
    void setUp() {
        adminOrderService = new AdminOrderService(orderRepository);
    }

    @Test
    void listShowsEveryStudentsOrdersNewestFirstWithSnapshotsAndIdentity() {
        Order newer = order(20L, user(2L, "ada", "Ada"), OrderStatus.CONFIRMED, true, "Gate A", "Notebook snapshot");
        Order older = order(11L, user(3L, "ben", "Ben"), OrderStatus.PENDING, false, "Library", "Snack snapshot");
        when(orderRepository.findAllDetailed()).thenReturn(List.of(newer, older));

        List<AdminOrderResponse> orders = adminOrderService.listOrders();

        assertThat(orders).extracting(AdminOrderResponse::id).containsExactly(20L, 11L);
        assertThat(orders).extracting(response -> response.student().loginIdentifier()).containsExactly("ada", "ben");
        assertThat(orders).extracting(response -> response.student().displayName()).containsExactly("Ada", "Ben");
        assertThat(orders.getFirst().items()).singleElement().satisfies(item -> {
            assertThat(item.productNameSnapshot()).isEqualTo("Notebook snapshot");
            assertThat(item.unitPriceSnapshot()).isEqualByComparingTo("10.00");
            assertThat(item.quantity()).isEqualTo(2);
        });
        assertThat(orders).extracting(AdminOrderResponse::status)
                .containsExactly(OrderStatus.CONFIRMED, OrderStatus.PENDING);
        assertThat(orders.toString()).doesNotContain("secret-hash");
    }

    @Test
    void listIsAnEmptyArrayWhenNoOrdersExist() {
        when(orderRepository.findAllDetailed()).thenReturn(List.of());

        assertThat(adminOrderService.listOrders()).isEmpty();
    }

    @Test
    void detailsReturnTheOrderWithoutAPassword() {
        Order existing = order(20L, user(2L, "ada", "Ada"), OrderStatus.CONFIRMED, true, "Gate A", "Notebook snapshot");
        when(orderRepository.findDetailedById(20L)).thenReturn(Optional.of(existing));

        AdminOrderResponse response = adminOrderService.getOrder(20L);

        assertThat(response.id()).isEqualTo(20L);
        assertThat(response.pickupPoint()).isEqualTo("Gate A");
        assertThat(response.remark()).isEqualTo("leave at desk");
        assertThat(response.simulatedPaymentCompleted()).isTrue();
        assertThat(response.student().id()).isEqualTo(2L);
        assertThat(response.student().loginIdentifier()).isEqualTo("ada");
        assertThat(response.student().displayName()).isEqualTo("Ada");
        assertThat(response.items()).singleElement().satisfies(item ->
                assertThat(item.productNameSnapshot()).isEqualTo("Notebook snapshot"));
        assertThat(response.toString()).doesNotContain("secret-hash");
    }

    @Test
    void missingOrderReturnsNotFound() {
        when(orderRepository.findDetailedById(44L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminOrderService.getOrder(44L))
                .isInstanceOf(OrderNotFoundException.class)
                .extracting("orderId")
                .isEqualTo(44L);
    }

    @Test
    void confirmedPaidOrderBecomesReadyForPickupWithoutChangingStockPaymentOrItems() {
        Order existing = order(20L, user(2L, "ada", "Ada"), OrderStatus.CONFIRMED, true, "Gate A", "Notebook snapshot");
        Product product = existing.getItems().getFirst().getProduct();
        when(orderRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(existing));
        when(orderRepository.findDetailedById(20L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(existing)).thenReturn(existing);

        AdminOrderResponse response = adminOrderService.markReadyForPickup(20L, OrderStatus.READY_FOR_PICKUP);

        assertThat(response.status()).isEqualTo(OrderStatus.READY_FOR_PICKUP);
        assertThat(response.simulatedPaymentCompleted()).isTrue();
        assertThat(existing.getStatus()).isEqualTo(OrderStatus.READY_FOR_PICKUP);
        assertThat(existing.isSimulatedPaymentCompleted()).isTrue();
        assertThat(existing.getItems()).singleElement().satisfies(item -> {
            assertThat(item.getProductNameSnapshot()).isEqualTo("Notebook snapshot");
            assertThat(item.getQuantity()).isEqualTo(2);
        });
        assertThat(product.getStock()).isEqualTo(8);
        assertThat(existing.getUser().getLoginIdentifier()).isEqualTo("ada");
    }

    @Test
    void pendingOrderCannotMoveDirectlyToReadyForPickup() {
        assertRejected(OrderStatus.PENDING, true, OrderStatus.READY_FOR_PICKUP);
    }

    @Test
    void unpaidConfirmedOrderIsRejected() {
        assertRejected(OrderStatus.CONFIRMED, false, OrderStatus.READY_FOR_PICKUP);
    }

    @Test
    void cancelledOrderIsRejected() {
        assertRejected(OrderStatus.CANCELLED, false, OrderStatus.READY_FOR_PICKUP);
    }

    @Test
    void readyForPickupCannotBeUpdatedAgain() {
        assertRejected(OrderStatus.READY_FOR_PICKUP, true, OrderStatus.READY_FOR_PICKUP);
    }

    @Test
    void anyOtherRequestedStatusIsRejected() {
        assertRejected(OrderStatus.CONFIRMED, true, OrderStatus.COMPLETED);
        assertRejected(OrderStatus.CONFIRMED, true, OrderStatus.CANCELLED);
    }

    @Test
    void missingOrderCannotBeUpdated() {
        when(orderRepository.findByIdForUpdate(44L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminOrderService.markReadyForPickup(44L, OrderStatus.READY_FOR_PICKUP))
                .isInstanceOf(OrderNotFoundException.class);
        verify(orderRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private void assertRejected(OrderStatus current, boolean paid, OrderStatus requested) {
        Order existing = order(20L, user(2L, "ada", "Ada"), current, paid, "Gate A", "Notebook snapshot");
        int stock = existing.getItems().getFirst().getProduct().getStock();
        when(orderRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> adminOrderService.markReadyForPickup(20L, requested))
                .isInstanceOf(InvalidOrderStatusTransitionException.class);

        assertThat(existing.getStatus()).isEqualTo(current);
        assertThat(existing.isSimulatedPaymentCompleted()).isEqualTo(paid);
        assertThat(existing.getItems()).hasSize(1);
        assertThat(existing.getItems().getFirst().getProduct().getStock()).isEqualTo(stock);
        verify(orderRepository, never()).save(existing);
    }

    private static User user(Long id, String loginIdentifier, String displayName) {
        User user = new User();
        setId(user, id);
        user.setLoginIdentifier(loginIdentifier);
        user.setDisplayName(displayName);
        user.setPasswordHash("secret-hash");
        user.setRole(UserRole.STUDENT_SHOPPER);
        return user;
    }

    private static Order order(
            Long id,
            User user,
            OrderStatus status,
            boolean paid,
            String pickupPoint,
            String snapshotName
    ) {
        Product product = new Product();
        setId(product, 3L);
        product.setName("Current catalogue name");
        product.setPrice(new BigDecimal("12.50"));
        product.setStock(8);
        OrderItem item = new OrderItem();
        setId(item, 9L);
        item.setProduct(product);
        item.setProductNameSnapshot(snapshotName);
        item.setUnitPriceSnapshot(new BigDecimal("10.00"));
        item.setQuantity(2);
        Order order = new Order();
        setId(order, id);
        order.setUser(user);
        order.setStatus(status);
        order.setSimulatedPaymentCompleted(paid);
        order.setPickupPoint(pickupPoint);
        order.setRemark("leave at desk");
        order.addItem(item);
        return order;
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
