package com.cmjd.food_ordering.service;

import com.cmjd.food_ordering.dto.*;
import com.cmjd.food_ordering.entity.*;
import com.cmjd.food_ordering.enums.FoodStatus;
import com.cmjd.food_ordering.enums.OrderStatus;
import com.cmjd.food_ordering.exception.BadRequestException;
import com.cmjd.food_ordering.exception.ResourceNotFoundException;
import com.cmjd.food_ordering.repository.*;
import com.cmjd.food_ordering.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;

    /** Place an order from the given items, or from the user's cart if no items are sent. */
    public OrderResponse placeOrder(OrderRequest req) {
        User user = currentUser();

        List<OrderItemRequest> lines = (req == null) ? null : req.items();
        boolean fromCart = (lines == null || lines.isEmpty());
        Cart cart = null;

        if (fromCart) {
            cart = cartRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new BadRequestException("Cart is empty"));
            lines = cart.getItems().stream()
                    .map(i -> new OrderItemRequest(i.getFood().getId(), i.getQuantity()))
                    .toList();
            if (lines.isEmpty()) {
                throw new BadRequestException("Cart is empty");
            }
        }

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PLACED)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest line : lines) {
            Food food = foodRepository.findById(line.foodId())
                    .orElseThrow(() -> new ResourceNotFoundException("Food not found: " + line.foodId()));
            if (food.getStatus() != FoodStatus.AVAILABLE) {
                throw new BadRequestException(food.getName() + " is out of stock");
            }
            order.getItems().add(OrderItem.builder()
                    .order(order)
                    .food(food)
                    .quantity(line.quantity())
                    .price(food.getPrice())      // price at the time of ordering
                    .build());
            total = total.add(food.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        if (fromCart) {
            cart.getItems().clear();             // cart is emptied after ordering
        }
        log.info("Order placed: id={}, user={}, total={}", saved.getId(), user.getEmail(), total);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        User user = currentUser();
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        Order order = find(id);
        checkOwnerOrAdmin(order);
        return toResponse(order);
    }

    // ADMIN: PLACED -> PREPARING -> DELIVERED (or CANCELLED)
    public OrderResponse updateStatus(Long id, OrderStatus newStatus) {
        Order order = find(id);
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order is already " + order.getStatus() + " and cannot be changed");
        }
        log.info("Order {} status: {} -> {}", id, order.getStatus(), newStatus);
        order.setStatus(newStatus);
        return toResponse(orderRepository.save(order));
    }

    // CUSTOMER: cancel own order, only while it is still PLACED
    public OrderResponse cancel(Long id) {
        Order order = find(id);
        checkOwnerOrAdmin(order);
        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException("Only PLACED orders can be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        log.info("Order {} cancelled", id);
        return toResponse(orderRepository.save(order));
    }

    // ---------- helpers ----------

    private User currentUser() {
        return userRepository.findByEmail(SecurityUtil.currentEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Order find(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    private void checkOwnerOrAdmin(Order order) {
        if (!SecurityUtil.isAdmin()
                && !order.getUser().getEmail().equals(SecurityUtil.currentEmail())) {
            throw new AccessDeniedException("Not your order");
        }
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(i.getFood().getId(), i.getFood().getName(),
                        i.getQuantity(), i.getPrice()))
                .toList();
        User u = o.getUser();
        return new OrderResponse(o.getId(), u.getId(), u.getName(), u.getEmail(),
                o.getStatus(), o.getTotalAmount(), o.getCreatedAt(), items);
    }
}
