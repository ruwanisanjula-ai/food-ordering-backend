package com.cmjd.food_ordering.controller;

import com.cmjd.food_ordering.dto.OrderRequest;
import com.cmjd.food_ordering.dto.OrderResponse;
import com.cmjd.food_ordering.dto.OrderStatusRequest;
import com.cmjd.food_ordering.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Body {"items":[{"foodId":1,"quantity":2}]}  -  or no items: order the whole cart
    @PostMapping
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody(required = false) OrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(req));
    }

    @GetMapping("/my")
    public List<OrderResponse> myOrders() {
        return orderService.getMyOrders();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> allOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest req) {
        return orderService.updateStatus(id, req.status());
    }

    @PutMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }
}
