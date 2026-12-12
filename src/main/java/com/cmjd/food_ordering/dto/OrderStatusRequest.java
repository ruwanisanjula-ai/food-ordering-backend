package com.cmjd.food_ordering.dto;

import com.cmjd.food_ordering.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull(message = "Status is required") OrderStatus status) {
}
