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
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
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

    @Test
    void shouldDeactivateProductSuccessfully() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ProductEntity product = new ProductEntity();
        product.setId(100L);
        product.setShop(shop);
        product.setCategory(category);
        product.setName("Laptop");
        product.setActive(true);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(product));

        // Act
        productService.deactivateProduct(100L);

        // Assert
        assertFalse(product.isActive());

        // Verify
        verify(productRepository).findByIdAndShop_Id(100L, 1L);
        verify(productRepository).save(product);
    }

    @Test
    void shouldRejectProductDeactivationWhenProductDoesNotBelongToCurrentShop() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productService.deactivateProduct(100L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "PRODUCT_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productRepository, never())
                .save(any(ProductEntity.class));
    }

    @Test
    void shouldReturnPaginatedProductsForCurrentShop() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ProductEntity product1 = new ProductEntity();
        product1.setId(100L);
        product1.setShop(shop);
        product1.setCategory(category);
        product1.setName("Laptop");
        product1.setSku("LAP001");
        product1.setPurchasePrice(new BigDecimal("40000.00"));
        product1.setSellingPrice(new BigDecimal("50000.00"));
        product1.setStockQuantity(10);
        product1.setActive(true);

        ProductEntity product2 = new ProductEntity();
        product2.setId(101L);
        product2.setShop(shop);
        product2.setCategory(category);
        product2.setName("Keyboard");
        product2.setSku("KEY001");
        product2.setPurchasePrice(new BigDecimal("500.00"));
        product2.setSellingPrice(new BigDecimal("800.00"));
        product2.setStockQuantity(20);
        product2.setActive(true);

        Pageable pageable = PageRequest.of(
                0,
                2,
                Sort.by("name").ascending()
        );

        Page<ProductEntity> productPage = new PageImpl<>(
                List.of(product1, product2),
                pageable,
                2
        );

        when(productRepository.searchProducts(
                1L, null, null, true, pageable
        )).thenReturn(productPage);

        // Act
        Page<ProductResponse> response = productService.getProducts(
                null,
                null,
                true,
                pageable
        );

        // Assert
        assertEquals(2, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(2, response.getContent().size());

        assertEquals("Laptop", response.getContent().get(0).name());
        assertEquals("Keyboard", response.getContent().get(1).name());

        assertEquals(100L, response.getContent().get(0).id());
        assertEquals(101L, response.getContent().get(1).id());

        // Verify
        verify(productRepository).searchProducts(
                1L, null, null, true, pageable
        );
    }

    @Test
    void shouldSearchProductsByNameOrSku() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        String search = "Laptop";

        Pageable pageable = PageRequest.of(0, 10);

        ProductEntity product = new ProductEntity();
        product.setId(100L);
        product.setShop(shop);
        product.setCategory(category);
        product.setName("Gaming Laptop");
        product.setSku("LAP001");
        product.setPurchasePrice(new BigDecimal("40000.00"));
        product.setSellingPrice(new BigDecimal("50000.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        Page<ProductEntity> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        when(productRepository.searchProducts(
                1L, search, null, true, pageable
        )).thenReturn(productPage);

        // Act
        Page<ProductResponse> response = productService.getProducts(
                search,
                null,
                true,
                pageable
        );

        // Assert
        assertEquals(1, response.getTotalElements());
        assertEquals("Gaming Laptop", response.getContent().get(0).name());
        assertEquals("LAP001", response.getContent().get(0).sku());

        // Verify
        verify(productRepository).searchProducts(
                1L, search, null, true, pageable
        );
    }

    @Test
    void shouldFilterProductsByCategory() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        Long categoryId = 10L;
        Pageable pageable = PageRequest.of(0, 10);

        ProductEntity product = new ProductEntity();
        product.setId(100L);
        product.setShop(shop);
        product.setCategory(category);
        product.setName("Laptop");
        product.setSku("LAP001");
        product.setPurchasePrice(new BigDecimal("40000.00"));
        product.setSellingPrice(new BigDecimal("50000.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        Page<ProductEntity> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        when(productRepository.searchProducts(
                1L, null, categoryId, true, pageable
        )).thenReturn(productPage);

        // Act
        Page<ProductResponse> response = productService.getProducts(
                null,
                categoryId,
                true,
                pageable
        );

        // Assert
        assertEquals(1, response.getTotalElements());
        assertEquals(categoryId, response.getContent().get(0).categoryId());
        assertEquals("Electronics", response.getContent().get(0).categoryName());

        // Verify
        verify(productRepository).searchProducts(
                1L, null, categoryId, true, pageable
        );
    }

    @Test
    void shouldIncludeInactiveProductsWhenActiveOnlyIsFalse() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        Pageable pageable = PageRequest.of(0, 10);

        ProductEntity inactiveProduct = new ProductEntity();
        inactiveProduct.setId(102L);
        inactiveProduct.setShop(shop);
        inactiveProduct.setCategory(category);
        inactiveProduct.setName("Old Mouse");
        inactiveProduct.setSku("MOU001");
        inactiveProduct.setPurchasePrice(new BigDecimal("200.00"));
        inactiveProduct.setSellingPrice(new BigDecimal("350.00"));
        inactiveProduct.setStockQuantity(0);
        inactiveProduct.setActive(false);

        Page<ProductEntity> productPage = new PageImpl<>(
                List.of(inactiveProduct),
                pageable,
                1
        );

        when(productRepository.searchProducts(
                1L, null, null, false, pageable
        )).thenReturn(productPage);

        // Act
        Page<ProductResponse> response = productService.getProducts(
                null,
                null,
                false,
                pageable
        );

        // Assert
        assertEquals(1, response.getTotalElements());
        assertFalse(response.getContent().get(0).active());

        // Verify
        verify(productRepository).searchProducts(
                1L, null, null, false, pageable
        );
    }

    @Test
    void shouldTrimSearchTextBeforeCallingRepository() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        Pageable pageable = PageRequest.of(0, 10);

        when(productRepository.searchProducts(
                1L, "Laptop", null, true, pageable
        )).thenReturn(Page.empty(pageable));

        // Act
        productService.getProducts(
                " Laptop ",
                null,
                true,
                pageable
        );

        // Assert
        verify(productRepository).searchProducts(
                1L, "Laptop", null, true, pageable
        );
    }

    @Test
    void shouldApplyCombinedProductFilters() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        Pageable pageable = PageRequest.of(0, 10);

        ProductEntity product = new ProductEntity();
        product.setId(103L);
        product.setShop(shop);
        product.setCategory(category);
        product.setName("Dell Laptop");
        product.setSku("LAP003");
        product.setPurchasePrice(new BigDecimal("40000.00"));
        product.setSellingPrice(new BigDecimal("50000.00"));
        product.setStockQuantity(5);
        product.setActive(true);

        Page<ProductEntity> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        when(productRepository.searchProducts(
                1L, "Laptop", 10L, true, pageable
        )).thenReturn(productPage);

        // Act
        Page<ProductResponse> response = productService.getProducts(
                " Laptop ",
                10L,
                true,
                pageable
        );

        // Assert
        assertEquals(1, response.getTotalElements());
        assertEquals("Dell Laptop", response.getContent().get(0).name());
        assertEquals(10L, response.getContent().get(0).categoryId());
        assertTrue(response.getContent().get(0).active());

        // Verify
        verify(productRepository).searchProducts(
                1L, "Laptop", 10L, true, pageable
        );
    }

}