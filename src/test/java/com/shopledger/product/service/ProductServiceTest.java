package com.shopledger.product.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.category.entity.CategoryEntity;
import com.shopledger.category.repository.CategoryRepository;
import com.shopledger.common.exception.ApiException;
import com.shopledger.product.dto.CreateProductRequest;
import com.shopledger.product.entity.ProductEntity;
import com.shopledger.product.repository.ProductRepository;
import com.shopledger.product.service.impl.ProductServiceImpl;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.Optional;
import com.shopledger.product.dto.CreateProductRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ShopRepository shopRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ProductServiceImpl productService;

    private ShopEntity shop;
    private CategoryEntity category;

    @BeforeEach
    void setUp() {

        shop = new ShopEntity();
        shop.setId(1L);

        category = new CategoryEntity();
        category.setId(10L);
        category.setName("Electronics");
        category.setShop(shop);
        category.setActive(true);
    }

    @Test
    void shouldCreateProductSuccessfully() {

        // Arrange: prepare test data and mock responses

        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.existsByShop_IdAndSkuIgnoreCase(1L, "LAP001"))
                .thenReturn(false);

        when(categoryRepository.findByIdAndShop_IdAndActiveTrue(10L, 1L))
                .thenReturn(Optional.of(category));

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        when(productRepository.save(any(ProductEntity.class)))
                .thenAnswer(invocation -> {
                    ProductEntity product = invocation.getArgument(0);
                    product.setId(100L);
                    return product;
                });

        // Act: execute the actual service method

        var response = productService.createProduct(
                new CreateProductRequest(
                        "  Laptop  ",
                        "  Business laptop  ",
                        "  LAP001  ",
                        "  BAR123  ",
                        new BigDecimal("40000.00"),
                        new BigDecimal("50000.00"),
                        10,
                        10L
                )
        );

        // Assert: verify the returned response

        assertNotNull(response);
        assertEquals(100L, response.id());
        assertEquals("Laptop", response.name());
        assertEquals("Business laptop", response.description());
        assertEquals("LAP001", response.sku());
        assertEquals("BAR123", response.barcode());
        assertEquals(new BigDecimal("40000.00"), response.purchasePrice());
        assertEquals(new BigDecimal("50000.00"), response.sellingPrice());
        assertEquals(10, response.stockQuantity());
        assertEquals(10L, response.categoryId());
        assertEquals("Electronics", response.categoryName());

        verify(productRepository).save(any(ProductEntity.class));
    }

    @Test
    void shouldRejectProductCreationWhenSkuAlreadyExists() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.existsByShop_IdAndSkuIgnoreCase(1L, "LAP001"))
                .thenReturn(true);

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productService.createProduct(
                        new CreateProductRequest(
                                "Laptop",
                                "Business laptop",
                                "LAP001",
                                "BAR123",
                                new BigDecimal("40000.00"),
                                new BigDecimal("50000.00"),
                                10,
                                10L
                        )
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());

        assertEquals(
                "PRODUCT_SKU_ALREADY_EXISTS",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository, never()).save(any(ProductEntity.class));
    }

    @Test
    void shouldRejectProductCreationWhenCategoryBelongsToAnotherShop() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.existsByShop_IdAndSkuIgnoreCase(1L, "LAP001"))
                .thenReturn(false);

        when(categoryRepository.findByIdAndShop_IdAndActiveTrue(10L, 1L))
                .thenReturn(Optional.empty());

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productService.createProduct(
                        new CreateProductRequest(
                                "Laptop",
                                "Business laptop",
                                "LAP001",
                                "BAR123",
                                new BigDecimal("40000.00"),
                                new BigDecimal("50000.00"),
                                10,
                                10L
                        )
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "CATEGORY_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository, never()).save(any(ProductEntity.class));

        verify(shopRepository, never()).findById(anyLong());
    }

    @Test
    void shouldRejectProductCreationWhenCategoryIsInactive() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.existsByShop_IdAndSkuIgnoreCase(1L, "LAP001"))
                .thenReturn(false);

        // The repository returns empty because inactive categories
        // are excluded by findByIdAndShop_IdAndActiveTrue().
        when(categoryRepository.findByIdAndShop_IdAndActiveTrue(10L, 1L))
                .thenReturn(Optional.empty());

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productService.createProduct(
                        new CreateProductRequest(
                                "Laptop",
                                "Business laptop",
                                "LAP001",
                                "BAR123",
                                new BigDecimal("40000.00"),
                                new BigDecimal("50000.00"),
                                10,
                                10L
                        )
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "CATEGORY_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository, never()).save(any(ProductEntity.class));

        verify(shopRepository, never()).findById(anyLong());
    }
}