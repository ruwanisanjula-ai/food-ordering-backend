package com.cmjd.food_ordering.service;

import com.cmjd.food_ordering.dto.PaymentRequest;
import com.cmjd.food_ordering.dto.PaymentResponse;
import com.cmjd.food_ordering.entity.Order;
import com.cmjd.food_ordering.entity.Payment;
import com.cmjd.food_ordering.enums.OrderStatus;
import com.cmjd.food_ordering.enums.PaymentStatus;
import com.cmjd.food_ordering.exception.BadRequestException;
import com.cmjd.food_ordering.exception.ConflictException;
import com.cmjd.food_ordering.exception.ResourceNotFoundException;
import com.cmjd.food_ordering.repository.OrderRepository;
import com.cmjd.food_ordering.repository.PaymentRepository;
import com.cmjd.food_ordering.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentResponse pay(PaymentRequest req) {
        Order order = orderRepository.findById(req.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + req.orderId()));
        checkOwnerOrAdmin(order);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot pay for a cancelled order");
        }
        if (paymentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new ConflictException("This order already has a payment");
        }
        if (req.amount().compareTo(order.getTotalAmount()) != 0) {
            throw new BadRequestException("Amount must equal the order total: " + order.getTotalAmount());
        }

        // CASH = pay on delivery (stays PENDING), anything else (CARD ...) is paid now
        PaymentStatus status = "CASH".equalsIgnoreCase(req.method())
                ? PaymentStatus.PENDING : PaymentStatus.COMPLETED;

        Payment saved = paymentRepository.save(Payment.builder()
                .order(order)
                .amount(req.amount())
                .method(req.method().trim().toUpperCase())
                .status(status)
                .build());
        log.info("Payment {} for order {}: {} ({})", saved.getId(), order.getId(), status, saved.getMethod());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        checkOwnerOrAdmin(order);
        return paymentRepository.findByOrderId(orderId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No payment for order: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAll() {
        return paymentRepository.findAll().stream().map(this::toResponse).toList();
    }

    // ADMIN: e.g. mark a CASH payment COMPLETED when the money is received
    public PaymentResponse updateStatus(Long id, PaymentStatus status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
        payment.setStatus(status);
        log.info("Payment {} status -> {}", id, status);
        return toResponse(paymentRepository.save(payment));
    }

    private void checkOwnerOrAdmin(Order order) {
        if (!SecurityUtil.isAdmin()
                && !order.getUser().getEmail().equals(SecurityUtil.currentEmail())) {
            throw new AccessDeniedException("Not your order");
        }
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getOrder().getId(), p.getAmount(),
                p.getMethod(), p.getStatus(), p.getCreatedAt());
    }
}
