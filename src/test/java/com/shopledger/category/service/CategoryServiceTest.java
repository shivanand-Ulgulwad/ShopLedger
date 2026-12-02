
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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ShopRepository shopRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void shouldCreateCategorySuccessfully() {

        // Arrange
        Long shopId = 1L;
        ShopEntity shop = new ShopEntity();

        CreateCategoryRequest request =
                new CreateCategoryRequest(
                        " Electronics ",
                        " Electronic products "
                );

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository
                .existsByShop_IdAndNameIgnoreCase(shopId, "Electronics"))
                .thenReturn(false);

        when(shopRepository.findById(shopId))
                .thenReturn(Optional.of(shop));

        when(categoryRepository.save(any(CategoryEntity.class)))
                .thenAnswer(invocation -> {
                    CategoryEntity category = invocation.getArgument(0);
                    category.setId(101L);
                    return category;
                });

        // Act
        CategoryResponse response =
                categoryService.createCategory(request);

        // Assert
        assertNotNull(response);
        assertEquals(101L, response.id());
        assertEquals("Electronics", response.name());
        assertEquals("Electronic products", response.description());
        assertTrue(response.active());

        // Verify the repository received the correct category
        ArgumentCaptor<CategoryEntity> captor =
                ArgumentCaptor.forClass(CategoryEntity.class);

        verify(categoryRepository).save(captor.capture());

        CategoryEntity savedCategory = captor.getValue();

        assertSame(shop, savedCategory.getShop());
        assertEquals("Electronics", savedCategory.getName());
        assertEquals(
                "Electronic products",
                savedCategory.getDescription()
        );

        verify(currentUserService).getCurrentShopId();
        verify(shopRepository).findById(shopId);
    }

    @Test
    void shouldRejectDuplicateCategory() {

        // Arrange
        Long shopId = 1L;

        CreateCategoryRequest request =
                new CreateCategoryRequest(
                        "Electronics",
                        "Electronic products"
                );

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository
                .existsByShop_IdAndNameIgnoreCase(shopId, "Electronics"))
                .thenReturn(true);

        // Act and Assert
        assertThrows(
                ApiException.class,
                () -> categoryService.createCategory(request)
        );

        // Verify that no category was saved
        verify(categoryRepository, never())
                .save(any(CategoryEntity.class));

        // Shop lookup should not happen after duplicate detection
        verify(shopRepository, never()).findById(anyLong());
    }


    @Test
    void shouldThrowExceptionWhenShopDoesNotExist() {

        // Arrange
        Long shopId = 1L;

        CreateCategoryRequest request =
                new CreateCategoryRequest(
                        "Electronics",
                        "Electronic products"
                );

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository
                .existsByShop_IdAndNameIgnoreCase(shopId, "Electronics"))
                .thenReturn(false);

        when(shopRepository.findById(shopId))
                .thenReturn(Optional.empty());

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.createCategory(request)
        );

        assertEquals(
                "SHOP_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify that no category was saved
        verify(categoryRepository, never())
                .save(any(CategoryEntity.class));
    }

    @Test
    void shouldNotAllowAccessToAnotherShopsCategory() {

        // Arrange
        Long currentShopId = 1L;
        Long anotherShopsCategoryId = 202L;

        when(currentUserService.getCurrentShopId())
                .thenReturn(currentShopId);

        when(categoryRepository.findByIdAndShop_Id(
                anotherShopsCategoryId,
                currentShopId
        )).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.getCategoryById(anotherShopsCategoryId)
        );

        // Assert
        assertEquals("CATEGORY_NOT_FOUND", exception.getErrorCode());

        verify(categoryRepository).findByIdAndShop_Id(
                anotherShopsCategoryId,
                currentShopId
        );
    }

    @Test
    void shouldUpdateCategorySuccessfully() {

        // Arrange
        Long shopId = 1L;
        Long categoryId = 101L;

        ShopEntity shop = new ShopEntity();

        CategoryEntity category = new CategoryEntity();
        category.setId(categoryId);
        category.setShop(shop);
        category.setName("Electronics");
        category.setDescription("Old description");

        UpdateCategoryRequest request =
                new UpdateCategoryRequest(
                        "Mobile Phones",
                        "Smartphones and accessories"
                );

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository.findByIdAndShop_Id(categoryId, shopId))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByShop_IdAndNameIgnoreCaseAndIdNot(
                shopId, "Mobile Phones", categoryId
        )).thenReturn(false);

        when(categoryRepository.save(any(CategoryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CategoryResponse response =
                categoryService.updateCategory(categoryId, request);

        // Assert
        assertEquals(categoryId, response.id());
        assertEquals("Mobile Phones", response.name());
        assertEquals("Smartphones and accessories", response.description());

        verify(categoryRepository).save(category);
    }

    @Test
    void shouldRejectDuplicateCategoryNameDuringUpdate() {

        // Arrange
        Long shopId = 1L;
        Long categoryId = 101L;

        CategoryEntity category = new CategoryEntity();
        category.setId(categoryId);
        category.setName("Electronics");

        UpdateCategoryRequest request =
                new UpdateCategoryRequest(
                        "Grocery",
                        "Updated description"
                );

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository.findByIdAndShop_Id(categoryId, shopId))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByShop_IdAndNameIgnoreCaseAndIdNot(
                shopId, "Grocery", categoryId
        )).thenReturn(true);

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.updateCategory(categoryId, request)
        );

        // Assert
        assertEquals("CATEGORY_ALREADY_EXISTS", exception.getErrorCode());

        verify(categoryRepository, never())
                .save(any(CategoryEntity.class));
    }

    @Test
    void shouldNotAllowUpdatingAnotherShopsCategory() {

        // Arrange
        Long currentShopId = 1L;
        Long anotherShopsCategoryId = 202L;

        UpdateCategoryRequest request =
                new UpdateCategoryRequest(
                        "Updated Category",
                        "Updated description"
                );

        when(currentUserService.getCurrentShopId())
                .thenReturn(currentShopId);

        when(categoryRepository.findByIdAndShop_Id(
                anotherShopsCategoryId,
                currentShopId
        )).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.updateCategory(
                        anotherShopsCategoryId,
                        request
                )
        );

        // Assert
        assertEquals("CATEGORY_NOT_FOUND", exception.getErrorCode());

        verify(categoryRepository, never())
                .save(any(CategoryEntity.class));

        verify(categoryRepository, never())
                .existsByShop_IdAndNameIgnoreCaseAndIdNot(
                        anyLong(), anyString(), anyLong()
                );
    }

    @Test
    void shouldDeactivateCategorySuccessfully() {

        // Arrange
        Long shopId = 1L;
        Long categoryId = 101L;

        ShopEntity shop = new ShopEntity();

        CategoryEntity category = new CategoryEntity();
        category.setId(categoryId);
        category.setShop(shop);
        category.setName("Electronics");
        category.setActive(true);

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository.findByIdAndShop_Id(categoryId, shopId))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(any(CategoryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        categoryService.deactivateCategory(categoryId);

        // Assert
        assertFalse(category.isActive());

        verify(categoryRepository).save(category);
    }

    @Test
    void shouldNotAllowDeactivatingAnotherShopsCategory() {

        // Arrange
        Long currentShopId = 1L;
        Long anotherShopsCategoryId = 202L;

        when(currentUserService.getCurrentShopId())
                .thenReturn(currentShopId);

        when(categoryRepository.findByIdAndShop_Id(
                anotherShopsCategoryId,
                currentShopId
        )).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.deactivateCategory(
                        anotherShopsCategoryId
                )
        );

        // Assert
        assertEquals("CATEGORY_NOT_FOUND", exception.getErrorCode());

        verify(categoryRepository, never())
                .save(any(CategoryEntity.class));
    }

    @Test
    void shouldGetCategoryByIdSuccessfully() {

        // Arrange
        Long shopId = 1L;
        Long categoryId = 101L;

        CategoryEntity category = new CategoryEntity();
        category.setId(categoryId);
        category.setName("Electronics");
        category.setDescription("Electronic products");
        category.setActive(true);

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository.findByIdAndShop_Id(categoryId, shopId))
                .thenReturn(Optional.of(category));

        // Act
        CategoryResponse response =
                categoryService.getCategoryById(categoryId);

        // Assert
        assertNotNull(response);
        assertEquals(101L, response.id());
        assertEquals("Electronics", response.name());
        assertEquals("Electronic products", response.description());
        assertTrue(response.active());

        verify(categoryRepository).findByIdAndShop_Id(categoryId, shopId);
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {

        // Arrange
        Long shopId = 1L;
        Long categoryId = 999L;

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository.findByIdAndShop_Id(categoryId, shopId))
                .thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> categoryService.getCategoryById(categoryId)
        );

        // Assert
        assertEquals("CATEGORY_NOT_FOUND", exception.getErrorCode());

        verify(categoryRepository)
                .findByIdAndShop_Id(categoryId, shopId);

        verify(categoryRepository, never())
                .save(any(CategoryEntity.class));
    }

    @Test
    void shouldGetAllActiveCategoriesWithPagination() {

        // Arrange
        Long shopId = 1L;

        CategoryEntity category1 = new CategoryEntity();
        category1.setId(101L);
        category1.setName("Electronics");
        category1.setDescription("Electronic products");
        category1.setActive(true);

        CategoryEntity category2 = new CategoryEntity();
        category2.setId(102L);
        category2.setName("Furniture");
        category2.setDescription("Furniture products");
        category2.setActive(true);

        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by("name").ascending()
        );

        Page<CategoryEntity> categoryPage =
                new PageImpl<>(List.of(category1, category2), pageable, 2);

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository.findAllByShop_IdAndActiveTrue(shopId, pageable))
                .thenReturn(categoryPage);

        // Act
        Page<CategoryResponse> response =
                categoryService.getAllCategories(
                        0, 10, "name", "asc", true
                );

        // Assert
        assertEquals(2, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals("Electronics", response.getContent().get(0).name());
        assertEquals("Furniture", response.getContent().get(1).name());

        verify(categoryRepository)
                .findAllByShop_IdAndActiveTrue(shopId, pageable);
    }

    @Test
    void shouldGetAllCategoriesIncludingInactiveWithPagination() {

        // Arrange
        Long shopId = 1L;

        CategoryEntity activeCategory = new CategoryEntity();
        activeCategory.setId(101L);
        activeCategory.setName("Electronics");
        activeCategory.setActive(true);

        CategoryEntity inactiveCategory = new CategoryEntity();
        inactiveCategory.setId(102L);
        inactiveCategory.setName("Furniture");
        inactiveCategory.setActive(false);

        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by("name").ascending()
        );

        Page<CategoryEntity> categoryPage =
                new PageImpl<>(
                        List.of(activeCategory, inactiveCategory),
                        pageable,
                        2
                );

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository.findAllByShop_Id(shopId, pageable))
                .thenReturn(categoryPage);

        // Act
        Page<CategoryResponse> response =
                categoryService.getAllCategories(
                        0, 10, "name", "asc", false
                );

        // Assert
        assertEquals(2, response.getTotalElements());
        assertTrue(response.getContent().get(0).active());
        assertFalse(response.getContent().get(1).active());

        verify(categoryRepository)
                .findAllByShop_Id(shopId, pageable);

        verify(categoryRepository, never())
                .findAllByShop_IdAndActiveTrue(
                        anyLong(), any(Pageable.class)
                );
    }

    @Test
    void shouldGetCategoriesInDescendingOrder() {

        // Arrange
        Long shopId = 1L;

        CategoryEntity category1 = new CategoryEntity();
        category1.setId(103L);
        category1.setName("Grocery");
        category1.setActive(true);

        CategoryEntity category2 = new CategoryEntity();
        category2.setId(102L);
        category2.setName("Furniture");
        category2.setActive(true);

        CategoryEntity category3 = new CategoryEntity();
        category3.setId(101L);
        category3.setName("Electronics");
        category3.setActive(true);

        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by("name").descending()
        );

        Page<CategoryEntity> categoryPage =
                new PageImpl<>(
                        List.of(category1, category2, category3),
                        pageable,
                        3
                );

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(categoryRepository.findAllByShop_IdAndActiveTrue(
                shopId, pageable
        )).thenReturn(categoryPage);

        // Act
        Page<CategoryResponse> response =
                categoryService.getAllCategories(
                        0, 10, "name", "desc", true
                );

        // Assert
        assertEquals(3, response.getTotalElements());
        assertEquals("Grocery", response.getContent().get(0).name());
        assertEquals("Furniture", response.getContent().get(1).name());
        assertEquals("Electronics", response.getContent().get(2).name());

        verify(categoryRepository)
                .findAllByShop_IdAndActiveTrue(shopId, pageable);
    }
}
