package com.campus.marketplace.order;

import com.campus.marketplace.catalogue.ProductNotFoundException;
import com.campus.marketplace.cart.UserNotFoundException;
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
import com.campus.marketplace.stock.StockAvailability;
import com.campus.marketplace.web.dto.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrderResponse checkout(Long userId, String pickupPoint, String remark) {
        String normalizedPickupPoint = normalizeRequired(pickupPoint);
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        Cart cart = cartRepository.findByUser_Id(userId).filter(existing -> !existing.getItems().isEmpty())
                .orElseThrow(EmptyCartException::new);

        List<Long> productIds = cart.getItems().stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .sorted()
                .toList();

        Map<Long, Product> lockedProducts = new LinkedHashMap<>();
        for (Long productId : productIds) {
            Product product = productRepository.findByIdForUpdate(productId)
                    .filter(candidate -> !candidate.isHidden())
                    .orElseThrow(() -> new ProductNotFoundException(productId));
            lockedProducts.put(productId, product);
        }

        Map<Long, Integer> requestedByProduct = new LinkedHashMap<>();
        for (CartItem item : cart.getItems()) {
            requestedByProduct.merge(item.getProduct().getId(), item.getQuantity(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> requested : requestedByProduct.entrySet()) {
            Product product = lockedProducts.get(requested.getKey());
            long pendingReserved = orderItemRepository.sumQuantityByProductIdAndStatus(
                    product.getId(),
                    OrderStatus.PENDING
            );
            StockAvailability.require(product, pendingReserved, requested.getValue());
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setSimulatedPaymentCompleted(false);
        order.setPickupPoint(normalizedPickupPoint);
        order.setRemark(normalizeOptional(remark));
        for (CartItem item : cart.getItems()) {
            Product product = lockedProducts.get(item.getProduct().getId());
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setProductNameSnapshot(product.getName());
            orderItem.setUnitPriceSnapshot(product.getPrice());
            orderItem.setQuantity(item.getQuantity());
            order.addItem(orderItem);
        }

        Order saved = orderRepository.save(order);
        cart.getItems().clear();
        cartRepository.save(cart);
        return OrderResponse.from(saved);
    }

    @Transactional
    public OrderResponse pay(Long userId, Long orderId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new OrderAccessDeniedException(orderId, userId);
        }
        requirePayable(order);

        List<Long> productIds = order.getItems().stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .sorted()
                .toList();

        Map<Long, Product> lockedProducts = new LinkedHashMap<>();
        for (Long productId : productIds) {
            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));
            lockedProducts.put(productId, product);
        }

        Map<Long, Integer> requestedByProduct = new LinkedHashMap<>();
        for (OrderItem item : order.getItems()) {
            requestedByProduct.merge(item.getProduct().getId(), item.getQuantity(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> requested : requestedByProduct.entrySet()) {
            Product product = lockedProducts.get(requested.getKey());
            long otherPending = orderItemRepository.sumQuantityByProductIdAndStatusExcludingOrder(
                    product.getId(),
                    OrderStatus.PENDING,
                    order.getId()
            );
            StockAvailability.require(product, otherPending, requested.getValue());
        }

        for (OrderItem item : order.getItems()) {
            Product product = lockedProducts.get(item.getProduct().getId());
            product.setStock(product.getStock() - item.getQuantity());
        }
        order.setSimulatedPaymentCompleted(true);
        order.setStatus(OrderStatus.CONFIRMED);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(Long userId) {
        userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        return orderRepository.findDetailedByUserId(userId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long userId, Long orderId) {
        userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        Order order = orderRepository.findDetailedById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        if (!order.getUser().getId().equals(userId)) {
            throw new OrderAccessDeniedException(orderId, userId);
        }
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse cancel(Long userId, Long orderId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new OrderAccessDeniedException(orderId, userId);
        }
        requireCancellable(order);
        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse receive(Long userId, Long orderId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new OrderAccessDeniedException(orderId, userId);
        }
        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP || !order.isSimulatedPaymentCompleted()) {
            throw new OrderNotPayableException(orderId, "Order cannot be marked received");
        }
        order.setStatus(OrderStatus.COMPLETED);
        return OrderResponse.from(orderRepository.save(order));
    }

    private static void requirePayable(Order order) {
        if (order.isSimulatedPaymentCompleted()) {
            throw new OrderNotPayableException(order.getId(), "Order is already paid");
        }
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            throw new OrderNotPayableException(order.getId(), "Order is already confirmed");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderNotPayableException(order.getId(), "Order is not pending");
        }
    }

    private static void requireCancellable(Order order) {
        if (order.isSimulatedPaymentCompleted()) {
            throw new OrderNotPayableException(order.getId(), "Order is already paid");
        }
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            throw new OrderNotPayableException(order.getId(), "Order is already confirmed");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderNotPayableException(order.getId(), "Order cannot be cancelled");
        }
    }

    private static String normalizeRequired(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidCheckoutRequestException("Pickup point is required");
        }
        return value.trim();
    }

    private static String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
