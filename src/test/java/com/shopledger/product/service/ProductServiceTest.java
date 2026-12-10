package com.shopledger.product.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.category.entity.CategoryEntity;
import com.shopledger.category.repository.CategoryRepository;
import com.shopledger.common.exception.ApiException;
import com.shopledger.product.dto.CreateProductRequest;
import com.shopledger.product.dto.ProductResponse;
import com.shopledger.product.dto.UpdateProductRequest;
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

    @Test
    void shouldRejectProductCreationWhenShopDoesNotExist() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.existsByShop_IdAndSkuIgnoreCase(1L, "LAP001"))
                .thenReturn(false);

        when(categoryRepository.findByIdAndShop_IdAndActiveTrue(10L, 1L))
                .thenReturn(Optional.of(category));

        when(shopRepository.findById(1L))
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
                "SHOP_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository, never()).save(any(ProductEntity.class));
    }

    @Test
    void shouldReturnProductWhenProductExistsInCurrentShop() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ProductEntity product = new ProductEntity();
        product.setId(100L);
        product.setShop(shop);
        product.setCategory(category);
        product.setName("Laptop");
        product.setDescription("Business laptop");
        product.setSku("LAP001");
        product.setBarcode("BAR123");
        product.setPurchasePrice(new BigDecimal("40000.00"));
        product.setSellingPrice(new BigDecimal("50000.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(product));

        // Act
        ProductResponse response = productService.getProductById(100L);

        // Assert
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
        assertTrue(response.active());

        // Verify
        verify(productRepository).findByIdAndShop_Id(100L, 1L);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotBelongToCurrentShop() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productService.getProductById(100L)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "PRODUCT_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository).findByIdAndShop_Id(100L, 1L);
    }

    @Test
    void shouldUpdateProductSuccessfully() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ProductEntity existingProduct = new ProductEntity();
        existingProduct.setId(100L);
        existingProduct.setShop(shop);
        existingProduct.setCategory(category);
        existingProduct.setName("Old Laptop");
        existingProduct.setSku("OLD001");
        existingProduct.setPurchasePrice(new BigDecimal("30000.00"));
        existingProduct.setSellingPrice(new BigDecimal("40000.00"));
        existingProduct.setStockQuantity(5);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.existsByShop_IdAndSkuIgnoreCaseAndIdNot(
                1L, "LAP001", 100L
        )).thenReturn(false);

        when(categoryRepository.findByIdAndShop_IdAndActiveTrue(10L, 1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(ProductEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProductRequest request = new UpdateProductRequest(
                "Laptop",
                "Updated business laptop",
                "LAP001",
                "BAR123",
                new BigDecimal("45000.00"),
                new BigDecimal("55000.00"),
                15,
                10L
        );

        // Act
        ProductResponse response = productService.updateProduct(100L, request);

        // Assert
        assertEquals(100L, response.id());
        assertEquals("Laptop", response.name());
        assertEquals("Updated business laptop", response.description());
        assertEquals("LAP001", response.sku());
        assertEquals("BAR123", response.barcode());
        assertEquals(new BigDecimal("45000.00"), response.purchasePrice());
        assertEquals(new BigDecimal("55000.00"), response.sellingPrice());
        assertEquals(15, response.stockQuantity());
        assertEquals(10L, response.categoryId());
        assertEquals("Electronics", response.categoryName());

        // Verify
        verify(productRepository).save(existingProduct);
    }

    @Test
    void shouldRejectProductUpdateWhenSkuAlreadyExists() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ProductEntity existingProduct = new ProductEntity();
        existingProduct.setId(100L);
        existingProduct.setShop(shop);
        existingProduct.setCategory(category);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.existsByShop_IdAndSkuIgnoreCaseAndIdNot(
                1L, "LAP002", 100L
        )).thenReturn(true);

        UpdateProductRequest request = new UpdateProductRequest(
                "Laptop",
                "Business laptop",
                "LAP002",
                "BAR123",
                new BigDecimal("40000.00"),
                new BigDecimal("50000.00"),
                10,
                10L
        );

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productService.updateProduct(100L, request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());

        assertEquals(
                "PRODUCT_SKU_ALREADY_EXISTS",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository, never()).save(any(ProductEntity.class));

        verify(categoryRepository, never())
                .findByIdAndShop_IdAndActiveTrue(anyLong(), anyLong());
    }

    @Test
    void shouldRejectProductUpdateWhenProductDoesNotBelongToCurrentShop() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        UpdateProductRequest request = new UpdateProductRequest(
                "Laptop",
                "Business laptop",
                "LAP001",
                "BAR123",
                new BigDecimal("40000.00"),
                new BigDecimal("50000.00"),
                10,
                10L
        );

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productService.updateProduct(100L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "PRODUCT_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository, never())
                .existsByShop_IdAndSkuIgnoreCaseAndIdNot(
                        anyLong(), anyString(), anyLong()
                );

        verify(productRepository, never())
                .save(any(ProductEntity.class));

        verify(categoryRepository, never())
                .findByIdAndShop_IdAndActiveTrue(anyLong(), anyLong());
    }

    @Test
    void shouldRejectProductUpdateWhenCategoryIsUnavailable() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ProductEntity existingProduct = new ProductEntity();
        existingProduct.setId(100L);
        existingProduct.setShop(shop);
        existingProduct.setCategory(category);
        existingProduct.setName("Old Laptop");
        existingProduct.setSku("OLD001");

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.existsByShop_IdAndSkuIgnoreCaseAndIdNot(
                1L, "LAP001", 100L
        )).thenReturn(false);

        when(categoryRepository.findByIdAndShop_IdAndActiveTrue(10L, 1L))
                .thenReturn(Optional.empty());

        UpdateProductRequest request = new UpdateProductRequest(
                "Laptop",
                "Business laptop",
                "LAP001",
                "BAR123",
                new BigDecimal("40000.00"),
                new BigDecimal("50000.00"),
                10,
                10L
        );

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productService.updateProduct(100L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "CATEGORY_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository, never())
                .save(any(ProductEntity.class));
    }
}