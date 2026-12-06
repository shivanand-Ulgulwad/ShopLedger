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

    @Test
    void shouldNotAllowShopToDeactivateAnotherShopsCategory() {

        // Arrange: create Shop A
        ShopEntity shopA = new ShopEntity();
        shopA.setShopCode("SERVICE007");
        shopA.setName("Shop A");

        ShopEntity savedShopA = shopRepository.saveAndFlush(shopA);

        // Arrange: create Shop B
        ShopEntity shopB = new ShopEntity();
        shopB.setShopCode("SERVICE008");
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

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.deactivateCategory(createdCategory.id())
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        // Verify category still exists and remains active
        var category = categoryRepository
                .findById(createdCategory.id())
                .orElseThrow();

        assertTrue(category.isActive());
        assertEquals(savedShopA.getId(), category.getShop().getId());
    }

    @Test
    void shouldUpdateCategorySuccessfully() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SERVICE009");
        shop.setName("Update Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShop.getId());

        // Create the original category
        CategoryResponse createdCategory = categoryService.createCategory(
                new CreateCategoryRequest(
                        "Electronics",
                        "Electronic products"
                )
        );

        // Prepare update request
        UpdateCategoryRequest updateRequest =
                new UpdateCategoryRequest(
                        "  Groceries  ",
                        "  Food and household products  "
                );

        // Act: update the category
        CategoryResponse updatedCategory = categoryService.updateCategory(
                createdCategory.id(),
                updateRequest
        );

        // Assert: verify response
        assertEquals(createdCategory.id(), updatedCategory.id());
        assertEquals("Groceries", updatedCategory.name());
        assertEquals(
                "Food and household products",
                updatedCategory.description()
        );
        assertTrue(updatedCategory.active());

        // Verify actual database values
        var savedCategory = categoryRepository
                .findById(createdCategory.id())
                .orElseThrow();

        assertEquals("Groceries", savedCategory.getName());
        assertEquals(
                "Food and household products",
                savedCategory.getDescription()
        );
        assertEquals(savedShop.getId(), savedCategory.getShop().getId());
    }

    @Test
    void shouldDeactivateCategorySuccessfully() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SERVICE010");
        shop.setName("Deactivation Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShop.getId());

        // Create a category
        CategoryResponse createdCategory = categoryService.createCategory(
                new CreateCategoryRequest(
                        "Electronics",
                        "Electronic products"
                )
        );

        // Act: deactivate the category
        categoryService.deactivateCategory(createdCategory.id());

        // Assert: retrieve the category from the database
        var savedCategory = categoryRepository
                .findById(createdCategory.id())
                .orElseThrow();

        assertFalse(savedCategory.isActive());
        assertEquals("Electronics", savedCategory.getName());
        assertEquals(savedShop.getId(), savedCategory.getShop().getId());
    }

    @Test
    void shouldReturnPaginatedAndSortedCategories() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SERVICE011");
        shop.setName("Pagination Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShop.getId());

        // Create three categories
        categoryService.createCategory(
                new CreateCategoryRequest("Appliances", "Home appliances")
        );

        categoryService.createCategory(
                new CreateCategoryRequest("Clothing", "Clothing products")
        );

        categoryService.createCategory(
                new CreateCategoryRequest("Electronics", "Electronic products")
        );

        // Act: request page 0, size 2, descending by name
        var result = categoryService.getAllCategories(
                0,
                2,
                "name",
                "desc",
                false
        );

        // Assert: pagination
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals(2, result.getTotalPages());

        // Assert: descending order
        assertEquals("Electronics", result.getContent().get(0).name());
        assertEquals("Clothing", result.getContent().get(1).name());
    }

    @Test
    void shouldReturnOnlyActiveCategoriesWhenActiveOnlyIsTrue() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SERVICE012");
        shop.setName("Active Filter Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        when(currentUserService.getCurrentShopId())
                .thenReturn(savedShop.getId());

        // Create three categories
        categoryService.createCategory(
                new CreateCategoryRequest("Electronics", "Electronic products")
        );

        CategoryResponse groceries = categoryService.createCategory(
                new CreateCategoryRequest("Groceries", "Food products")
        );

        categoryService.createCategory(
                new CreateCategoryRequest("Clothing", "Clothing products")
        );

        // Deactivate Groceries
        categoryService.deactivateCategory(groceries.id());

        // Act: request active categories only
        var result = categoryService.getAllCategories(
                0,
                10,
                "name",
                "asc",
                true
        );

        // Assert
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());

        assertTrue(result.getContent().stream()
                .allMatch(CategoryResponse::active));

        assertTrue(result.getContent().stream()
                .anyMatch(category -> category.name().equals("Electronics")));

        assertTrue(result.getContent().stream()
                .anyMatch(category -> category.name().equals("Clothing")));

        assertFalse(result.getContent().stream()
                .anyMatch(category -> category.name().equals("Groceries")));
    }

    @Test
    void shouldReturnCategoriesOnlyForCurrentShop() {
        // Create two shops
        ShopEntity shopA = new ShopEntity();
        shopA.setShopCode("SERVICE013");
        shopA.setName("Shop A");
        shopA = shopRepository.save(shopA);

        ShopEntity shopB = new ShopEntity();
        shopB.setShopCode("SERVICE014");
        shopB.setName("Shop B");
        shopB = shopRepository.save(shopB);

        // Create a category for Shop A
        when(currentUserService.getCurrentShopId()).thenReturn(shopA.getId());

        categoryService.createCategory(
                new CreateCategoryRequest("Electronics", "Electronic products")
        );

        // Switch to Shop B and create its category
        when(currentUserService.getCurrentShopId()).thenReturn(shopB.getId());

        categoryService.createCategory(
                new CreateCategoryRequest("Groceries", "Food products")
        );

        // Switch back to Shop A and retrieve categories
        when(currentUserService.getCurrentShopId()).thenReturn(shopA.getId());

        var result = categoryService.getAllCategories(
                0, 10, "name", "asc", false
        );

        // Verify that Shop A sees only its own category
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("Electronics", result.getContent().get(0).name());
    }


}

