package com.cmjd.food_ordering.dto;

import java.math.BigDecimal;

public record CartItemResponse(Long foodId, String foodName, BigDecimal price,
                               Integer quantity, BigDecimal subtotal) {
}
