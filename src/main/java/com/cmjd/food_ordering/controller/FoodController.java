package com.cmjd.food_ordering.controller;

import com.cmjd.food_ordering.dto.FoodRequest;
import com.cmjd.food_ordering.dto.FoodResponse;
import com.cmjd.food_ordering.service.FoodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
@RequiredArgsConstructor
public class FoodController {

    private final FoodService foodService;

    // GET /api/foods  or  GET /api/foods?categoryId=1
    @GetMapping
    public List<FoodResponse> getAll(@RequestParam(required = false) Long categoryId) {
        return foodService.getAll(categoryId);
    }

    @GetMapping("/{id}")
    public FoodResponse getById(@PathVariable Long id) {
        return foodService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FoodResponse> create(@Valid @RequestBody FoodRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(foodService.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public FoodResponse update(@PathVariable Long id, @Valid @RequestBody FoodRequest req) {
        return foodService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        foodService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
