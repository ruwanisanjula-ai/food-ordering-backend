package com.cmjd.food_ordering.service;

import com.cmjd.food_ordering.dto.CartItemRequest;
import com.cmjd.food_ordering.dto.CartItemResponse;
import com.cmjd.food_ordering.dto.CartResponse;
import com.cmjd.food_ordering.entity.Cart;
import com.cmjd.food_ordering.entity.CartItem;
import com.cmjd.food_ordering.entity.Food;
import com.cmjd.food_ordering.entity.User;
import com.cmjd.food_ordering.enums.FoodStatus;
import com.cmjd.food_ordering.exception.BadRequestException;
import com.cmjd.food_ordering.exception.ResourceNotFoundException;
import com.cmjd.food_ordering.repository.CartRepository;
import com.cmjd.food_ordering.repository.FoodRepository;
import com.cmjd.food_ordering.repository.UserRepository;
import com.cmjd.food_ordering.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;

    public CartResponse getMyCart() {
        return toResponse(myCart());
    }

    public CartResponse addItem(CartItemRequest req) {
        Cart cart = myCart();
        Food food = findFood(req.foodId());
        if (food.getStatus() != FoodStatus.AVAILABLE) {
            throw new BadRequestException(food.getName() + " is out of stock");
        }

        CartItem existing = findItem(cart, food.getId());
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + req.quantity());
        } else {
            cart.getItems().add(CartItem.builder()
                    .cart(cart).food(food).quantity(req.quantity()).build());
        }
        log.info("Cart: added foodId={} x{} for {}", food.getId(), req.quantity(), SecurityUtil.currentEmail());
        return toResponse(cartRepository.save(cart));
    }

    public CartResponse updateQuantity(Long foodId, int quantity) {
        Cart cart = myCart();
        CartItem item = findItem(cart, foodId);
        if (item == null) {
            throw new ResourceNotFoundException("Item not in cart: " + foodId);
        }
        item.setQuantity(quantity);
        return toResponse(cartRepository.save(cart));
    }

    public CartResponse removeItem(Long foodId) {
        Cart cart = myCart();
        boolean removed = cart.getItems().removeIf(i -> i.getFood().getId().equals(foodId));
        if (!removed) {
            throw new ResourceNotFoundException("Item not in cart: " + foodId);
        }
        log.info("Cart: removed foodId={} for {}", foodId, SecurityUtil.currentEmail());
        return toResponse(cartRepository.save(cart));
    }

    public CartResponse clear() {
        Cart cart = myCart();
        cart.getItems().clear();
        log.info("Cart cleared for {}", SecurityUtil.currentEmail());
        return toResponse(cartRepository.save(cart));
    }

    // ---------- helpers ----------

    private Cart myCart() {
        User user = userRepository.findByEmail(SecurityUtil.currentEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
    }

    private CartItem findItem(Cart cart, Long foodId) {
        return cart.getItems().stream()
                .filter(i -> i.getFood().getId().equals(foodId))
                .findFirst().orElse(null);
    }

    private Food findFood(Long id) {
        return foodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food not found: " + id));
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(i -> new CartItemResponse(
                        i.getFood().getId(),
                        i.getFood().getName(),
                        i.getFood().getPrice(),
                        i.getQuantity(),
                        i.getFood().getPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        BigDecimal total = items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(cart.getId(), items, total);
    }
}
