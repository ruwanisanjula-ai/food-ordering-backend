package com.cmjd.food_ordering.dto;

import com.cmjd.food_ordering.enums.FoodStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record FoodRequest(
        @NotBlank(message = "Food name is required") String name,
        String description,
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than 0") BigDecimal price,
        @NotNull(message = "Category is required") Long categoryId,
        FoodStatus status) {
}
