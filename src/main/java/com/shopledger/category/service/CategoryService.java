
package com.shopledger.category.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.category.dto.CategoryResponse;
import com.shopledger.category.dto.CreateCategoryRequest;
import com.shopledger.category.dto.UpdateCategoryRequest;
import com.shopledger.category.entity.CategoryEntity;
import com.shopledger.category.repository.CategoryRepository;
import com.shopledger.common.exception.ApiException;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ShopRepository shopRepository;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {

        Long shopId = currentUserService.getCurrentShopId();

        String categoryName = request.name().trim();

        if (categoryRepository.existsByShop_IdAndNameIgnoreCase(
                shopId, categoryName)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "CATEGORY_ALREADY_EXISTS",
                    "A category with this name already exists"
            );
        }

        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "SHOP_NOT_FOUND",
                        "Shop was not found"
                ));

        CategoryEntity category = new CategoryEntity();
        category.setShop(shop);
        category.setName(categoryName);
        category.setDescription(normalizeDescription(request.description()));

        CategoryEntity savedCategory = categoryRepository.save(category);

        return mapToResponse(savedCategory);
    }

    @Transactional(readOnly = true)
    public Page<CategoryResponse> getAllCategories(
            int page,
            int size,
            String sortBy,
            String direction,
            boolean activeOnly) {

        Long shopId = currentUserService.getCurrentShopId();

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CategoryEntity> categories;

        if (activeOnly) {
            categories = categoryRepository
                    .findAllByShop_IdAndActiveTrue(shopId, pageable);
        } else {
            categories = categoryRepository
                    .findAllByShop_Id(shopId, pageable);
        }

        return categories.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {

        Long shopId = currentUserService.getCurrentShopId();

        CategoryEntity category = categoryRepository
                .findByIdAndShop_Id(categoryId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CATEGORY_NOT_FOUND",
                        "Category was not found"
                ));

        return mapToResponse(category);
    }

    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    @Transactional
    public CategoryResponse updateCategory(
            Long categoryId,
            UpdateCategoryRequest request
    ) {

        Long shopId = currentUserService.getCurrentShopId();

        CategoryEntity category = categoryRepository
                .findByIdAndShop_Id(categoryId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CATEGORY_NOT_FOUND",
                        "Category was not found"
                ));

        String categoryName = request.name().trim();

        boolean duplicateName = categoryRepository
                .existsByShop_IdAndNameIgnoreCaseAndIdNot(
                        shopId,
                        categoryName,
                        categoryId
                );

        if (duplicateName) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "CATEGORY_ALREADY_EXISTS",
                    "A category with this name already exists"
            );
        }

        category.setName(categoryName);
        category.setDescription(normalizeDescription(request.description()));

        CategoryEntity updatedCategory = categoryRepository.save(category);

        return mapToResponse(updatedCategory);
    }

    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    @Transactional
    public void deactivateCategory(Long categoryId) {

        Long shopId = currentUserService.getCurrentShopId();

        CategoryEntity category = categoryRepository
                .findByIdAndShop_Id(categoryId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CATEGORY_NOT_FOUND",
                        "Category was not found"
                ));

        category.setActive(false);

        categoryRepository.save(category);
    }

    private CategoryResponse mapToResponse(CategoryEntity category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.isActive(),
                category.getCreatedAt()
        );
    }

    private String normalizeDescription(String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }
}
