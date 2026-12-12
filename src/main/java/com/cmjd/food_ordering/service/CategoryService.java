package com.cmjd.food_ordering.service;

import com.cmjd.food_ordering.dto.CategoryRequest;
import com.cmjd.food_ordering.dto.CategoryResponse;
import com.cmjd.food_ordering.entity.Category;
import com.cmjd.food_ordering.exception.BadRequestException;
import com.cmjd.food_ordering.exception.ConflictException;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final FoodRepository foodRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return toResponse(find(id));
    }

    public CategoryResponse create(CategoryRequest req) {
        String name = req.name().trim();
        if (categoryRepository.existsByName(name)) {
            throw new ConflictException("Category already exists: " + name);
        }
        Category saved = categoryRepository.save(Category.builder().name(name).build());
        log.info("Category created: id={}, name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    public CategoryResponse update(Long id, CategoryRequest req) {
        Category category = find(id);
        String name = req.name().trim();
        if (!category.getName().equals(name) && categoryRepository.existsByName(name)) {
            throw new ConflictException("Category already exists: " + name);
        }
        category.setName(name);
        log.info("Category updated: id={}", id);
        return toResponse(categoryRepository.save(category));
    }

    public void delete(Long id) {
        Category category = find(id);
        if (!foodRepository.findByCategoryId(id).isEmpty()) {
            throw new BadRequestException("Cannot delete a category that still has foods");
        }
        categoryRepository.delete(category);
        log.info("Category deleted: id={}", id);
    }

    private Category find(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName());
    }
}
