package com.cmjd.food_ordering.controller;

import com.cmjd.food_ordering.dto.PaymentRequest;
import com.cmjd.food_ordering.dto.PaymentResponse;
import com.cmjd.food_ordering.dto.PaymentStatusRequest;
import com.cmjd.food_ordering.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.pay(req));
    }

    @GetMapping("/order/{orderId}")
    public PaymentResponse getByOrder(@PathVariable Long orderId) {
        return paymentService.getByOrder(orderId);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PaymentResponse> getAll() {
        return paymentService.getAll();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse updateStatus(@PathVariable Long id, @Valid @RequestBody PaymentStatusRequest req) {
        return paymentService.updateStatus(id, req.status());
    }
}
