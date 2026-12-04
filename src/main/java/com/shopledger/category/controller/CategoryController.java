package com.shopledger.category.controller;

import com.shopledger.category.dto.CategoryResponse;
import com.shopledger.category.dto.CreateCategoryRequest;
import com.shopledger.category.dto.UpdateCategoryRequest;
import com.shopledger.category.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Validated
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {

        CategoryResponse response = categoryService.createCategory(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<CategoryResponse>> getAllCategories(
            @RequestParam(defaultValue = "0")
            @Min(0) int page,


            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size,

            @RequestParam(defaultValue = "name")
            @Pattern(regexp = "name|createdAt|id")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            @Pattern(regexp = "(?i)asc|desc")
            String direction,
            @RequestParam(defaultValue = "true")
            boolean activeOnly) {

        Page<CategoryResponse> response =
                categoryService.getAllCategories(page, size, sortBy, direction,activeOnly);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable @Min(1) Long categoryId) {

        CategoryResponse response = categoryService.getCategoryById(categoryId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody UpdateCategoryRequest request) {

        CategoryResponse response =
                categoryService.updateCategory(categoryId, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deactivateCategory(
            @PathVariable Long categoryId) {

        categoryService.deactivateCategory(categoryId);

        return ResponseEntity.noContent().build();
    }
}