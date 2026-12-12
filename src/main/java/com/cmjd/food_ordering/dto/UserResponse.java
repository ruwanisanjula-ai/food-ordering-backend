package com.cmjd.food_ordering.dto;

import com.cmjd.food_ordering.enums.Role;

public record UserResponse(Long id, String name, String email, Role role) {
}
