package com.cmjd.food_ordering.dto;

import jakarta.validation.Valid;

import java.util.List;

/** items may be empty/null - then the order is built from the user cart. */
public record OrderRequest(List<@Valid OrderItemRequest> items) {
}
