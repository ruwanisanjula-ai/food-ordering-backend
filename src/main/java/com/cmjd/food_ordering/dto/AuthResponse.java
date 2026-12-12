package com.cmjd.food_ordering.dto;

public record AuthResponse(
        String token,
        String name,
        String email,
        String role
) {
}
