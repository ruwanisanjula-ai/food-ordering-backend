package com.cmjd.food_ordering.controller;

import com.cmjd.food_ordering.dto.CartItemRequest;
import com.cmjd.food_ordering.dto.CartQuantityRequest;
import com.cmjd.food_ordering.dto.CartResponse;
import com.cmjd.food_ordering.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

// Every call works on the cart of the logged-in user (taken from the JWT)
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponse getMyCart() {
        return cartService.getMyCart();
    }

    @PostMapping("/items")
    public CartResponse addItem(@Valid @RequestBody CartItemRequest req) {
        return cartService.addItem(req);
    }

    @PutMapping("/items/{foodId}")
    public CartResponse updateQuantity(@PathVariable Long foodId,
                                       @Valid @RequestBody CartQuantityRequest req) {
        return cartService.updateQuantity(foodId, req.quantity());
    }

    @DeleteMapping("/items/{foodId}")
    public CartResponse removeItem(@PathVariable Long foodId) {
        return cartService.removeItem(foodId);
    }

    @DeleteMapping
    public CartResponse clear() {
        return cartService.clear();
    }
}
