
package com.shopledger.category.repository;

import com.shopledger.category.entity.CategoryEntity;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class CategoryRepositoryIntegrationTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndRetrieveCategoryWithShop() {

        // Arrange: create and save a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SHOP001");
        shop.setName("Test Retail Store");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        // Arrange: create a category belonging to that shop
        CategoryEntity category = new CategoryEntity();
        category.setShop(savedShop);
        category.setName("Electronics");
        category.setDescription("Electronic products");

        // Act: save the category
        CategoryEntity savedCategory =
                categoryRepository.saveAndFlush(category);

        // Clear the persistence context so we retrieve it again
        // from the database.
        entityManager.clear();

        // Assert
        CategoryEntity retrievedCategory = categoryRepository
                .findById(savedCategory.getId())
                .orElseThrow();

        assertNotNull(retrievedCategory.getId());
        assertEquals("Electronics", retrievedCategory.getName());
        assertEquals("Electronic products", retrievedCategory.getDescription());
        assertTrue(retrievedCategory.isActive());
        assertNotNull(retrievedCategory.getCreatedAt());
        assertEquals(savedShop.getId(), retrievedCategory.getShop().getId());
    }

    @Test
    void shouldNotFindCategoryWhenItBelongsToAnotherShop() {

        // Arrange: create two different shops
        ShopEntity shopA = new ShopEntity();
        shopA.setShopCode("SHOP002");
        shopA.setName("Shop A");

        ShopEntity shopB = new ShopEntity();
        shopB.setShopCode("SHOP003");
        shopB.setName("Shop B");

        ShopEntity savedShopA = shopRepository.saveAndFlush(shopA);
        ShopEntity savedShopB = shopRepository.saveAndFlush(shopB);

        // Create a category belonging to Shop A
        CategoryEntity category = new CategoryEntity();
        category.setShop(savedShopA);
        category.setName("Electronics");

        CategoryEntity savedCategory =
                categoryRepository.saveAndFlush(category);

        // Act: search using the correct shop ID
        var resultForCorrectShop = categoryRepository
                .findByIdAndShop_Id(savedCategory.getId(), savedShopA.getId());

        // Act: search using the wrong shop ID
        var resultForWrongShop = categoryRepository
                .findByIdAndShop_Id(savedCategory.getId(), savedShopB.getId());

        // Assert
        assertTrue(resultForCorrectShop.isPresent());
        assertFalse(resultForWrongShop.isPresent());
    }

    @Test
    void shouldReturnOnlyCategoriesBelongingToRequestedShop() {

        // Arrange: create two shops
        ShopEntity shopA = new ShopEntity();
        shopA.setShopCode("SHOP004");
        shopA.setName("Shop A");

        ShopEntity shopB = new ShopEntity();
        shopB.setShopCode("SHOP005");
        shopB.setName("Shop B");

        ShopEntity savedShopA = shopRepository.saveAndFlush(shopA);
        ShopEntity savedShopB = shopRepository.saveAndFlush(shopB);

        // Create categories for Shop A
        CategoryEntity category1 = new CategoryEntity();
        category1.setShop(savedShopA);
        category1.setName("Electronics");

        CategoryEntity category2 = new CategoryEntity();
        category2.setShop(savedShopA);
        category2.setName("Groceries");

        // Create a category for Shop B
        CategoryEntity category3 = new CategoryEntity();
        category3.setShop(savedShopB);
        category3.setName("Clothing");

        categoryRepository.save(category1);
        categoryRepository.save(category2);
        categoryRepository.save(category3);

        categoryRepository.flush();

        // Act: fetch categories belonging only to Shop A
        var result = categoryRepository.findAllByShop_Id(
                savedShopA.getId(),
                org.springframework.data.domain.PageRequest.of(0, 10)
        );

        // Assert
        assertEquals(2, result.getTotalElements());

        assertTrue(result.getContent().stream()
                .allMatch(category ->
                        category.getShop().getId().equals(savedShopA.getId())
                )
        );

        assertTrue(result.getContent().stream()
                .anyMatch(category -> category.getName().equals("Electronics"))
        );

        assertTrue(result.getContent().stream()
                .anyMatch(category -> category.getName().equals("Groceries"))
        );
    }

    @Test
    void shouldReturnOnlyActiveCategoriesForRequestedShop() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SHOP006");
        shop.setName("Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        // Create an active category
        CategoryEntity activeCategory = new CategoryEntity();
        activeCategory.setShop(savedShop);
        activeCategory.setName("Electronics");
        activeCategory.setActive(true);

        // Create an inactive category
        CategoryEntity inactiveCategory = new CategoryEntity();
        inactiveCategory.setShop(savedShop);
        inactiveCategory.setName("Old Products");
        inactiveCategory.setActive(false);

        categoryRepository.save(activeCategory);
        categoryRepository.save(inactiveCategory);
        categoryRepository.flush();

        // Act
        var result = categoryRepository.findAllByShop_IdAndActiveTrue(
                savedShop.getId(),
                org.springframework.data.domain.PageRequest.of(0, 10)
        );

        // Assert
        assertEquals(1, result.getTotalElements());
        assertEquals("Electronics", result.getContent().get(0).getName());
        assertTrue(result.getContent().get(0).isActive());
    }

    @Test
    void shouldDetectCategoryNameWithoutConsideringCase() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SHOP007");
        shop.setName("Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        // Create a category
        CategoryEntity category = new CategoryEntity();
        category.setShop(savedShop);
        category.setName("Electronics");

        categoryRepository.saveAndFlush(category);

        // Act: search using different letter cases
        boolean exactCase = categoryRepository
                .existsByShop_IdAndNameIgnoreCase(
                        savedShop.getId(), "Electronics"
                );

        boolean lowerCase = categoryRepository
                .existsByShop_IdAndNameIgnoreCase(
                        savedShop.getId(), "electronics"
                );

        boolean upperCase = categoryRepository
                .existsByShop_IdAndNameIgnoreCase(
                        savedShop.getId(), "ELECTRONICS"
                );

        boolean differentName = categoryRepository
                .existsByShop_IdAndNameIgnoreCase(
                        savedShop.getId(), "Groceries"
                );

        // Assert
        assertTrue(exactCase);
        assertTrue(lowerCase);
        assertTrue(upperCase);
        assertFalse(differentName);
    }

    @Test
    void shouldRejectDuplicateCategoryNameWithinSameShop() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SHOP008");
        shop.setName("Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        // Create the first category
        CategoryEntity firstCategory = new CategoryEntity();
        firstCategory.setShop(savedShop);
        firstCategory.setName("Electronics");

        categoryRepository.saveAndFlush(firstCategory);

        // Create another category with the same name and same shop
        CategoryEntity duplicateCategory = new CategoryEntity();
        duplicateCategory.setShop(savedShop);
        duplicateCategory.setName("Electronics");

        // Act and Assert
        assertThrows(
                org.springframework.dao.DataIntegrityViolationException.class,
                () -> categoryRepository.saveAndFlush(duplicateCategory)
        );
    }

    @Test
    void shouldAllowSameCategoryNameInDifferentShops() {

        // Arrange: create two shops
        ShopEntity shopA = new ShopEntity();
        shopA.setShopCode("SHOP009");
        shopA.setName("Shop A");

        ShopEntity shopB = new ShopEntity();
        shopB.setShopCode("SHOP010");
        shopB.setName("Shop B");

        ShopEntity savedShopA = shopRepository.saveAndFlush(shopA);
        ShopEntity savedShopB = shopRepository.saveAndFlush(shopB);

        // Create Electronics category for Shop A
        CategoryEntity categoryA = new CategoryEntity();
        categoryA.setShop(savedShopA);
        categoryA.setName("Electronics");

        // Create Electronics category for Shop B
        CategoryEntity categoryB = new CategoryEntity();
        categoryB.setShop(savedShopB);
        categoryB.setName("Electronics");

        // Act: save both categories
        CategoryEntity savedCategoryA =
                categoryRepository.saveAndFlush(categoryA);

        CategoryEntity savedCategoryB =
                categoryRepository.saveAndFlush(categoryB);

        // Assert
        assertNotNull(savedCategoryA.getId());
        assertNotNull(savedCategoryB.getId());

        assertNotEquals(savedCategoryA.getId(), savedCategoryB.getId());

        assertEquals("Electronics", savedCategoryA.getName());
        assertEquals("Electronics", savedCategoryB.getName());

        assertEquals(savedShopA.getId(), savedCategoryA.getShop().getId());
        assertEquals(savedShopB.getId(), savedCategoryB.getShop().getId());
    }

    @Test
    void shouldDetectDuplicateNameExcludingCurrentCategoryId() {

        // Arrange: create a shop
        ShopEntity shop = new ShopEntity();
        shop.setShopCode("SHOP011");
        shop.setName("Test Shop");

        ShopEntity savedShop = shopRepository.saveAndFlush(shop);

        // Create first category
        CategoryEntity firstCategory = new CategoryEntity();
        firstCategory.setShop(savedShop);
        firstCategory.setName("Electronics");

        CategoryEntity savedFirstCategory =
                categoryRepository.saveAndFlush(firstCategory);

        // Create second category
        CategoryEntity secondCategory = new CategoryEntity();
        secondCategory.setShop(savedShop);
        secondCategory.setName("Groceries");

        CategoryEntity savedSecondCategory =
                categoryRepository.saveAndFlush(secondCategory);

        // Act: check the first category's existing name
        boolean sameCategory = categoryRepository
                .existsByShop_IdAndNameIgnoreCaseAndIdNot(
                        savedShop.getId(),
                        "Electronics",
                        savedFirstCategory.getId()
                );

        // Check whether another category already uses that name
        boolean anotherCategory = categoryRepository
                .existsByShop_IdAndNameIgnoreCaseAndIdNot(
                        savedShop.getId(),
                        "Electronics",
                        savedSecondCategory.getId()
                );

        // Assert
        assertFalse(sameCategory);
        assertTrue(anotherCategory);
    }
}

