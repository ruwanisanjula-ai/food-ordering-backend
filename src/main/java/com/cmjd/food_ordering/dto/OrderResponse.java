package com.cmjd.food_ordering.dto;

import com.cmjd.food_ordering.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, Long userId, String userName, String userEmail,
                            OrderStatus status, BigDecimal totalAmount,
                            LocalDateTime createdAt, List<OrderItemResponse> items) {
}
