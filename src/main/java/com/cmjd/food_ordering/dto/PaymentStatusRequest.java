package com.cmjd.food_ordering.dto;

import com.cmjd.food_ordering.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public record PaymentStatusRequest(@NotNull(message = "Status is required") PaymentStatus status) {
}
