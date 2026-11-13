package com.campus.marketplace.repository;

import com.campus.marketplace.domain.Category;
import com.campus.marketplace.domain.Order;
import com.campus.marketplace.domain.OrderItem;
import com.campus.marketplace.domain.OrderStatus;
import com.campus.marketplace.domain.Product;
import com.campus.marketplace.domain.User;
import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.stock.StockAvailability;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void listsOnlyThatStudentsOrdersNewestFirstWithSnapshots() {
        String suffix = Long.toString(System.nanoTime());
        User student = persistUser("student-" + suffix);
        User other = persistUser("other-" + suffix);
        Category category = persistCategory("hist-" + suffix);
        Product notebook = persistProduct(category, "Campus Notebook " + suffix, new BigDecimal("12.50"), 8);
        Product snack = persistProduct(category, "Campus Snack " + suffix, new BigDecimal("4.00"), 6);

        Order older = persistOrder(student, "Library", notebook, "Campus Notebook", new BigDecimal("9.00"), 1);
        Order newer = persistOrder(student, "Campus Gate A", snack, "Campus Snack", new BigDecimal("4.00"), 2);
        persistOrder(other, "Dorm", notebook, "Other Student Notebook", new BigDecimal("12.50"), 1);
        entityManager.flush();
        entityManager.getEntityManager().createNativeQuery("update orders set created_at = ? where id = ?")
                .setParameter(1, Timestamp.from(Instant.parse("2026-11-12T00:00:00Z")))
                .setParameter(2, older.getId())
                .executeUpdate();
        entityManager.getEntityManager().createNativeQuery("update orders set created_at = ? where id = ?")
                .setParameter(1, Timestamp.from(Instant.parse("2026-11-13T00:00:00Z")))
                .setParameter(2, newer.getId())
                .executeUpdate();
        entityManager.clear();

        assertThat(orderRepository.findDetailedByUserId(student.getId()))
                .extracting(Order::getId)
                .containsExactly(newer.getId(), older.getId());

        Order loaded = orderRepository.findDetailedById(newer.getId()).orElseThrow();
        assertThat(loaded.getUser().getId()).isEqualTo(student.getId());
        assertThat(loaded.getItems()).singleElement().satisfies(item -> {
            assertThat(item.getProductNameSnapshot()).isEqualTo("Campus Snack");
            assertThat(item.getUnitPriceSnapshot()).isEqualTo(new BigDecimal("4.00"));
            assertThat(item.getQuantity()).isEqualTo(2);
        });
        assertThat(orderRepository.findDetailedByUserId(student.getId()))
                .flatExtracting(Order::getItems)
                .extracting(OrderItem::getProductNameSnapshot)
                .containsExactly("Campus Snack", "Campus Notebook");
    }

    @Test
    void cancelledOrderNoLongerReservesStock() {
        String suffix = Long.toString(System.nanoTime());
        User student = persistUser("cancel-" + suffix);
        Category category = persistCategory("cancel-" + suffix);
        Product notebook = persistProduct(category, "Reserved Notebook " + suffix, new BigDecimal("12.50"), 5);
        Order order = persistOrder(student, "Campus Gate A", notebook, "Reserved Notebook", new BigDecimal("12.50"), 3);
        entityManager.flush();
        entityManager.clear();

        assertThat(orderItemRepository.sumQuantityByProductIdAndStatus(notebook.getId(), OrderStatus.PENDING))
                .isEqualTo(3L);
        assertThat(StockAvailability.availableUnits(5, 3L)).isEqualTo(2);

        Order pending = orderRepository.findById(order.getId()).orElseThrow();
        pending.setStatus(OrderStatus.CANCELLED);
        entityManager.flush();
        entityManager.clear();

        assertThat(orderItemRepository.sumQuantityByProductIdAndStatus(notebook.getId(), OrderStatus.PENDING))
                .isZero();
        assertThat(StockAvailability.availableUnits(5, 0L)).isEqualTo(5);
        Order cancelled = orderRepository.findDetailedById(order.getId()).orElseThrow();
        assertThat(cancelled.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(cancelled.isSimulatedPaymentCompleted()).isFalse();
        assertThat(cancelled.getItems()).hasSize(1);
        assertThat(entityManager.find(Product.class, notebook.getId()).getStock()).isEqualTo(5);
    }

    @Test
    void administratorListLoadsEveryStudentNewestFirstWithSnapshots() {
        String suffix = Long.toString(System.nanoTime());
        User ada = persistUser("ada-" + suffix);
        ada.setDisplayName("Ada");
        User ben = persistUser("ben-" + suffix);
        ben.setDisplayName("Ben");
        Category category = persistCategory("admin-" + suffix);
        Product notebook = persistProduct(category, "Admin Notebook " + suffix, new BigDecimal("12.50"), 8);
        Order older = persistOrder(ada, "Library", notebook, "Ada Notebook", new BigDecimal("9.00"), 1);
        Order middle = persistOrder(ben, "Dorm", notebook, "Ben Notebook", new BigDecimal("8.00"), 2);
        Order newer = persistOrder(ada, "Gate A", notebook, "Ada Newer", new BigDecimal("11.00"), 1);
        entityManager.flush();
        setCreatedAt(older, "2026-11-11T00:00:00Z");
        setCreatedAt(middle, "2026-11-12T00:00:00Z");
        setCreatedAt(newer, "2026-11-13T00:00:00Z");
        entityManager.clear();

        List<Order> orders = orderRepository.findAllDetailed();
        List<Long> ids = orders.stream().map(Order::getId).toList();
        assertThat(ids.indexOf(newer.getId())).isLessThan(ids.indexOf(middle.getId()));
        assertThat(ids.indexOf(middle.getId())).isLessThan(ids.indexOf(older.getId()));

        Order loadedNewer = orders.stream().filter(order -> order.getId().equals(newer.getId())).findFirst().orElseThrow();
        assertThat(loadedNewer.getUser().getLoginIdentifier()).isEqualTo("ada-" + suffix);
        assertThat(loadedNewer.getUser().getDisplayName()).isEqualTo("Ada");
        assertThat(loadedNewer.getItems()).singleElement().satisfies(item -> {
            assertThat(item.getProductNameSnapshot()).isEqualTo("Ada Newer");
            assertThat(item.getUnitPriceSnapshot()).isEqualByComparingTo("11.00");
            assertThat(item.getQuantity()).isEqualTo(1);
            assertThat(item.getProduct().getId()).isEqualTo(notebook.getId());
        });
    }

    private void setCreatedAt(Order order, String instant) {
        entityManager.getEntityManager().createNativeQuery("update orders set created_at = ? where id = ?")
                .setParameter(1, Timestamp.from(Instant.parse(instant)))
                .setParameter(2, order.getId())
                .executeUpdate();
    }

    private User persistUser(String loginIdentifier) {
        User user = new User();
        user.setLoginIdentifier(loginIdentifier);
        user.setPasswordHash("hash");
        user.setRole(UserRole.STUDENT_SHOPPER);
        user.setDisplayName(loginIdentifier);
        return entityManager.persist(user);
    }

    private Category persistCategory(String code) {
        Category category = new Category();
        category.setCode(code);
        category.setName(code);
        category.setSortOrder(1);
        return entityManager.persist(category);
    }

    private Product persistProduct(Category category, String name, BigDecimal price, int stock) {
        Product product = new Product();
        product.setCategory(category);
        product.setName(name);
        product.setPrice(price);
        product.setStock(stock);
        return entityManager.persist(product);
    }

    private Order persistOrder(
            User user,
            String pickupPoint,
            Product product,
            String snapshotName,
            BigDecimal snapshotPrice,
            int quantity
    ) {
        Order order = new Order();
        order.setUser(user);
        order.setPickupPoint(pickupPoint);
        order.setStatus(OrderStatus.PENDING);
        order.setSimulatedPaymentCompleted(false);
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setProductNameSnapshot(snapshotName);
        item.setUnitPriceSnapshot(snapshotPrice);
        item.setQuantity(quantity);
        order.addItem(item);
        return entityManager.persist(order);
    }
}
