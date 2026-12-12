package com.cmjd.food_ordering.service;

import com.cmjd.food_ordering.dto.FoodRequest;
import com.cmjd.food_ordering.dto.FoodResponse;
import com.cmjd.food_ordering.entity.Category;
import com.cmjd.food_ordering.entity.Food;
import com.cmjd.food_ordering.enums.FoodStatus;
import com.cmjd.food_ordering.exception.ResourceNotFoundException;
import com.cmjd.food_ordering.repository.CategoryRepository;
import com.cmjd.food_ordering.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FoodService {

    private final FoodRepository foodRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<FoodResponse> getAll(Long categoryId) {
        List<Food> foods = (categoryId == null)
                ? foodRepository.findAll()
                : foodRepository.findByCategoryId(categoryId);
        return foods.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FoodResponse getById(Long id) {
        return toResponse(find(id));
    }

    public FoodResponse create(FoodRequest req) {
        Food food = Food.builder()
                .name(req.name().trim())
                .description(req.description())
                .price(req.price())
                .status(req.status() != null ? req.status() : FoodStatus.AVAILABLE)
                .category(findCategory(req.categoryId()))
                .build();
        Food saved = foodRepository.save(food);
        log.info("Food created: id={}, name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    public FoodResponse update(Long id, FoodRequest req) {
        Food food = find(id);
        food.setName(req.name().trim());
        food.setDescription(req.description());
        food.setPrice(req.price());
        food.setCategory(findCategory(req.categoryId()));
        if (req.status() != null) {
            food.setStatus(req.status());
        }
        log.info("Food updated: id={}", id);
        return toResponse(foodRepository.save(food));
    }

    public void delete(Long id) {
        Food food = find(id);
        foodRepository.delete(food);
        foodRepository.flush();   // so a foreign-key problem shows up right here (-> 409)
        log.info("Food deleted: id={}", id);
    }

    private Food find(Long id) {
        return foodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food not found: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private FoodResponse toResponse(Food f) {
        Category c = f.getCategory();
        return new FoodResponse(f.getId(), f.getName(), f.getDescription(), f.getPrice(),
                f.getStatus(), c.getId(), c.getName());
    }
}
