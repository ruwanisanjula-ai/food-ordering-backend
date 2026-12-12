package com.cmjd.food_ordering.dto;

import com.cmjd.food_ordering.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(Long id, Long orderId, BigDecimal amount, String method,
                              PaymentStatus status, LocalDateTime createdAt) {
}
