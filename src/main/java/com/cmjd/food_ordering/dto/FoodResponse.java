package com.cmjd.food_ordering.dto;

import com.cmjd.food_ordering.enums.FoodStatus;

import java.math.BigDecimal;

public record FoodResponse(Long id, String name, String description, BigDecimal price,
                           FoodStatus status, Long categoryId, String categoryName) {
}
