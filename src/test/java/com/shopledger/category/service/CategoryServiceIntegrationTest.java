package com.shopledger.category.service;


import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.category.dto.CategoryResponse;
import com.shopledger.category.dto.CreateCategoryRequest;
import com.shopledger.category.dto.UpdateCategoryRequest;
import com.shopledger.category.repository.CategoryRepository;
import com.shopledger.common.exception.ApiException;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DataJpaTest
@ActiveProfiles("test")
class CategoryServiceIntegrationTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ShopRepository shopRepository;

    private CurrentUserService currentUserService;

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {

        currentUserService = mock(CurrentUserService.class);

        categoryService = new CategoryService(
                categoryRepository,
                shopRepository,
                currentUserService
        );
    }


    @Test
    void shouldCreateCategoryAndPersistItInDatabase() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SERVICE001");
        shop.setName("Service Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        // Tell the mocked CurrentUserService which shop is logged in
        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShop.getId());

        // Create request with extra spaces
        CreateCategoryRequest request = new CreateCategoryRequest(
                " Electronics ",
                " Electronic products "
        );

        // Act: call the real service
        CategoryResponse response = categoryService.createCategory(request);

        // Assert: verify the response
        assertNotNull(response.id());
        assertEquals("Electronics", response.name());
        assertEquals("Electronic products", response.description());
        assertTrue(response.active());

        // Assert: verify actual database persistence
        var savedCategory = categoryRepository
                .findById(response.id())
                .orElseThrow();

        assertEquals("Electronics", savedCategory.getName());
        assertEquals(savedShop.getId(), savedCategory.getShop().getId());
    }

    @Test
    void shouldRejectDuplicateCategoryNameIgnoringCase() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SERVICE002");
        shop.setName("Duplicate Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShop.getId());

        // Create the first category
        CreateCategoryRequest firstRequest =
                new CreateCategoryRequest("Electronics", "Electronic products");

        categoryService.createCategory(firstRequest);

        // Create another request with the same name in lowercase
        CreateCategoryRequest duplicateRequest =
                new CreateCategoryRequest("electronics", "Another description");

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.createCategory(duplicateRequest)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals(1, categoryRepository.count());
    }

    @Test
    void shouldNotAllowShopToAccessAnotherShopsCategory() {

        // Arrange: create Shop A
        ShopEntity shopA = new ShopEntity();
        shopA.setShopCode("SERVICE003");
        shopA.setName("Shop A");

        ShopEntity savedShopA = shopRepository.saveAndFlush(shopA);

        // Arrange: create Shop B
        ShopEntity shopB = new ShopEntity();
        shopB.setShopCode("SERVICE004");
        shopB.setName("Shop B");

        ShopEntity savedShopB = shopRepository.saveAndFlush(shopB);

        // Set Shop A as the current shop
        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShopA.getId());

        // Create category under Shop A
        CreateCategoryRequest request =
                new CreateCategoryRequest("Electronics", "Electronic products");

        CategoryResponse createdCategory =
                categoryService.createCategory(request);

        // Switch current shop to Shop B
        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShopB.getId());

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.getCategoryById(createdCategory.id())
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals(1, categoryRepository.count());
    }

    @Test
    void shouldNotAllowShopToUpdateAnotherShopsCategory() {

        // Arrange: create Shop A
        ShopEntity shopA = new ShopEntity();
        shopA.setShopCode("SERVICE005");
        shopA.setName("Shop A");

        ShopEntity savedShopA = shopRepository.saveAndFlush(shopA);

        // Arrange: create Shop B
        ShopEntity shopB = new ShopEntity();
        shopB.setShopCode("SERVICE006");
        shopB.setName("Shop B");

        ShopEntity savedShopB = shopRepository.saveAndFlush(shopB);

        // Set Shop A as the current shop
        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShopA.getId());

        // Create category under Shop A
        CategoryResponse createdCategory = categoryService.createCategory(
                new CreateCategoryRequest("Electronics", "Electronic products")
        );

        // Switch current shop to Shop B
        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShopB.getId());

        // Attempt to update Shop A's category
        UpdateCategoryRequest updateRequest =
                new UpdateCategoryRequest("Groceries", "Food products");

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.updateCategory(
                        createdCategory.id(),
                        updateRequest
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        // Verify the original database record remains unchanged
        var category = categoryRepository
                .findById(createdCategory.id())
                .orElseThrow();

        assertEquals("Electronics", category.getName());
        assertEquals("Electronic products", category.getDescription());
        assertEquals(savedShopA.getId(), category.getShop().getId());
    }

}

