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
import com.shopledger.product.service.ProductService;
import com.shopledger.product.service.impl.ProductServiceImpl;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;
import com.shopledger.testsupport.AbstractMySqlIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.when;

@DataJpaTest
@ActiveProfiles("mysql-test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import(ProductServiceImpl.class)
class ProductServiceIntegrationTest
        extends AbstractMySqlIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ShopRepository shopRepository;

    @MockitoBean
    private CurrentUserService currentUserService;

    @Autowired
    private TestEntityManager entityManager;

    private ShopEntity shop;
    private CategoryEntity category;

    private Long shopId;

    @BeforeEach
    void setUp() {

        shop = new ShopEntity();
        shop.setShopCode("TEST-SHOP-001");
        shop.setName("Test Retail Store");
        shop.setPhone("9876543210");
        shop.setAddress("Test Address");
        shop.setActive(true);

        entityManager.persist(shop);
        entityManager.flush();

        shopId = shop.getId();

        category = new CategoryEntity();
        category.setName("Electronics");
        category.setShop(shop);
        category.setActive(true);

        entityManager.persist(category);
        entityManager.flush();

        entityManager.clear();

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);
    }

    @Test
    void createProduct_shouldSaveProductSuccessfully() {

        CreateProductRequest request = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth wireless mouse",
                "MOUSE-001",
                "BARCODE-001",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        ProductResponse response = productService.createProduct(request);

        assertThat(response).isNotNull();
        assertThat(response.id()).isNotNull();
        assertThat(response.name()).isEqualTo("Wireless Mouse");
        assertThat(response.sku()).isEqualTo("MOUSE-001");
        assertThat(response.categoryId()).isEqualTo(category.getId());
        assertThat(response.categoryName()).isEqualTo("Electronics");
        assertThat(response.purchasePrice())
                .isEqualByComparingTo("400.00");
        assertThat(response.sellingPrice())
                .isEqualByComparingTo("600.00");
        assertThat(response.stockQuantity()).isEqualTo(20);
        assertThat(response.active()).isTrue();

        assertThat(productRepository.count()).isEqualTo(1);
    }

    @Test
    void createProduct_withDuplicateSku_shouldThrowException() {

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-001",
                "BARCODE-001",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        productService.createProduct(firstRequest);

        CreateProductRequest duplicateRequest = new CreateProductRequest(
                "Gaming Mouse",
                "RGB gaming mouse",
                "mouse-001",
                "BARCODE-002",
                new BigDecimal("700.00"),
                new BigDecimal("1000.00"),
                10,
                category.getId()
        );

        assertThatThrownBy(() ->
                productService.createProduct(duplicateRequest)
        )
                .isInstanceOf(ApiException.class);

        assertThat(productRepository.count()).isEqualTo(1);
    }

    @Test
    void createProduct_withCategoryFromAnotherShop_shouldThrowException() {

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-002");
        anotherShop.setName("Another Retail Store");
        anotherShop.setPhone("9876543211");
        anotherShop.setAddress("Another Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Clothing");
        anotherCategory.setShop(anotherShop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        CreateProductRequest request = new CreateProductRequest(
                "T-Shirt",
                "Cotton T-Shirt",
                "SHIRT-001",
                "BARCODE-003",
                new BigDecimal("200.00"),
                new BigDecimal("350.00"),
                10,
                anotherCategory.getId()
        );

        assertThatThrownBy(() ->
                productService.createProduct(request)
        )
                .isInstanceOf(ApiException.class);

        assertThat(productRepository.count()).isZero();
    }

    @Test
    void createProduct_withInactiveCategory_shouldThrowException() {

        CategoryEntity inactiveCategory =
                entityManager.find(CategoryEntity.class, category.getId());

        inactiveCategory.setActive(false);
        entityManager.flush();

        CreateProductRequest request = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth wireless mouse",
                "MOUSE-002",
                "BARCODE-004",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        assertThatThrownBy(() ->
                productService.createProduct(request)
        )
                .isInstanceOf(ApiException.class);

        assertThat(productRepository.count()).isZero();
    }

    @Test
    void getProductById_shouldReturnProductFromCurrentShop() {

        CreateProductRequest request = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth wireless mouse",
                "MOUSE-003",
                "BARCODE-005",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        ProductResponse createdProduct =
                productService.createProduct(request);

        ProductResponse response =
                productService.getProductById(createdProduct.id());

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(createdProduct.id());
        assertThat(response.name()).isEqualTo("Wireless Mouse");
        assertThat(response.sku()).isEqualTo("MOUSE-003");
        assertThat(response.categoryName()).isEqualTo("Electronics");
    }

    @Test
    void getProductById_fromAnotherShop_shouldThrowException() {

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-003");
        anotherShop.setName("Another Retail Store");
        anotherShop.setPhone("9876543212");
        anotherShop.setAddress("Another Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Clothing");
        anotherCategory.setShop(anotherShop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        ProductEntity anotherProduct = new ProductEntity();
        anotherProduct.setShop(anotherShop);
        anotherProduct.setCategory(anotherCategory);
        anotherProduct.setName("T-Shirt");
        anotherProduct.setSku("SHIRT-002");
        anotherProduct.setPurchasePrice(new BigDecimal("200.00"));
        anotherProduct.setSellingPrice(new BigDecimal("350.00"));
        anotherProduct.setStockQuantity(10);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        assertThatThrownBy(() ->
                productService.getProductById(anotherProduct.getId())
        )
                .isInstanceOf(ApiException.class);
    }

    @Test
    void updateProduct_shouldUpdateExistingProduct() {

        CreateProductRequest createRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-004",
                "BARCODE-006",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        ProductResponse createdProduct =
                productService.createProduct(createRequest);

        UpdateProductRequest updateRequest = new UpdateProductRequest(
                "Gaming Mouse",
                "RGB gaming mouse",
                "MOUSE-004",
                "BARCODE-007",
                new BigDecimal("700.00"),
                new BigDecimal("1000.00"),
                15,
                category.getId()
        );

        ProductResponse updatedProduct =
                productService.updateProduct(
                        createdProduct.id(),
                        updateRequest
                );

        assertThat(updatedProduct.id()).isEqualTo(createdProduct.id());
        assertThat(updatedProduct.name()).isEqualTo("Gaming Mouse");
        assertThat(updatedProduct.description()).isEqualTo("RGB gaming mouse");
        assertThat(updatedProduct.sku()).isEqualTo("MOUSE-004");
        assertThat(updatedProduct.barcode()).isEqualTo("BARCODE-007");
        assertThat(updatedProduct.purchasePrice())
                .isEqualByComparingTo("700.00");
        assertThat(updatedProduct.sellingPrice())
                .isEqualByComparingTo("1000.00");
        assertThat(updatedProduct.stockQuantity()).isEqualTo(15);

        assertThat(productRepository.count()).isEqualTo(1);
    }

    @Test
    void updateProduct_withDuplicateSku_shouldThrowException() {

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-005",
                "BARCODE-008",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        CreateProductRequest secondRequest = new CreateProductRequest(
                "Gaming Keyboard",
                "RGB keyboard",
                "KEYBOARD-001",
                "BARCODE-009",
                new BigDecimal("800.00"),
                new BigDecimal("1200.00"),
                10,
                category.getId()
        );

        ProductResponse firstProduct =
                productService.createProduct(firstRequest);

        productService.createProduct(secondRequest);

        UpdateProductRequest updateRequest = new UpdateProductRequest(
                "Wireless Mouse",
                "Updated mouse",
                "KEYBOARD-001",
                "BARCODE-010",
                new BigDecimal("450.00"),
                new BigDecimal("650.00"),
                25,
                category.getId()
        );

        assertThatThrownBy(() ->
                productService.updateProduct(
                        firstProduct.id(),
                        updateRequest
                )
        )
                .isInstanceOf(ApiException.class);

        assertThat(productRepository.count()).isEqualTo(2);
    }

    @Test
    void updateProduct_withCategoryFromAnotherShop_shouldThrowException() {

        CreateProductRequest createRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-006",
                "BARCODE-011",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        ProductResponse createdProduct =
                productService.createProduct(createRequest);

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-004");
        anotherShop.setName("Another Retail Store");
        anotherShop.setPhone("9876543213");
        anotherShop.setAddress("Another Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Clothing");
        anotherCategory.setShop(anotherShop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        UpdateProductRequest updateRequest = new UpdateProductRequest(
                "Wireless Mouse",
                "Updated mouse",
                "MOUSE-006",
                "BARCODE-012",
                new BigDecimal("450.00"),
                new BigDecimal("650.00"),
                25,
                anotherCategory.getId()
        );

        assertThatThrownBy(() ->
                productService.updateProduct(
                        createdProduct.id(),
                        updateRequest
                )
        )
                .isInstanceOf(ApiException.class);

        assertThat(productRepository.count()).isEqualTo(1);
    }

    @Test
    void updateProduct_withInactiveCategory_shouldThrowException() {

        CreateProductRequest createRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-007",
                "BARCODE-013",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        ProductResponse createdProduct =
                productService.createProduct(createRequest);

        CategoryEntity inactiveCategory =
                entityManager.find(CategoryEntity.class, category.getId());

        inactiveCategory.setActive(false);
        entityManager.flush();

        UpdateProductRequest updateRequest = new UpdateProductRequest(
                "Wireless Mouse",
                "Updated mouse",
                "MOUSE-007",
                "BARCODE-014",
                new BigDecimal("450.00"),
                new BigDecimal("650.00"),
                25,
                category.getId()
        );

        assertThatThrownBy(() ->
                productService.updateProduct(
                        createdProduct.id(),
                        updateRequest
                )
        )
                .isInstanceOf(ApiException.class);

        assertThat(productRepository.count()).isEqualTo(1);
    }

    @Test
    void deactivateProduct_shouldMarkProductAsInactive() {

        CreateProductRequest request = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-008",
                "BARCODE-015",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        ProductResponse createdProduct =
                productService.createProduct(request);

        productService.deactivateProduct(createdProduct.id());

        ProductEntity savedProduct = productRepository
                .findById(createdProduct.id())
                .orElseThrow();

        assertThat(savedProduct.isActive()).isFalse();

        // The product still exists in the database.
        assertThat(productRepository.count()).isEqualTo(1);
    }

    @Test
    void deactivateProduct_fromAnotherShop_shouldThrowException() {

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-005");
        anotherShop.setName("Another Retail Store");
        anotherShop.setPhone("9876543214");
        anotherShop.setAddress("Another Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Clothing");
        anotherCategory.setShop(anotherShop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        ProductEntity anotherProduct = new ProductEntity();
        anotherProduct.setShop(anotherShop);
        anotherProduct.setCategory(anotherCategory);
        anotherProduct.setName("T-Shirt");
        anotherProduct.setSku("SHIRT-003");
        anotherProduct.setPurchasePrice(new BigDecimal("200.00"));
        anotherProduct.setSellingPrice(new BigDecimal("350.00"));
        anotherProduct.setStockQuantity(10);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        assertThatThrownBy(() ->
                productService.deactivateProduct(anotherProduct.getId())
        )
                .isInstanceOf(ApiException.class);

        ProductEntity savedProduct = productRepository
                .findById(anotherProduct.getId())
                .orElseThrow();

        assertThat(savedProduct.isActive()).isTrue();
    }

    @Test
    void getProducts_shouldReturnOnlyCurrentShopProducts() {

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-009",
                "BARCODE-016",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        CreateProductRequest secondRequest = new CreateProductRequest(
                "Mechanical Keyboard",
                "RGB keyboard",
                "KEYBOARD-002",
                "BARCODE-017",
                new BigDecimal("800.00"),
                new BigDecimal("1200.00"),
                10,
                category.getId()
        );

        productService.createProduct(firstRequest);
        productService.createProduct(secondRequest);

        Pageable pageable = PageRequest.of(0, 10);

        Page<ProductResponse> response = productService.getProducts(
                null,
                null,
                false,
                pageable
        );

        assertThat(response.getContent().size()).isEqualTo(2);

        List<String> actualSkus = response.getContent()
                .stream()
                .map(ProductResponse::sku)
                .toList();

        assertThat(actualSkus.size()).isEqualTo(2);
        assertThat(actualSkus.contains("MOUSE-009")).isTrue();
        assertThat(actualSkus.contains("KEYBOARD-002")).isTrue();
    }

    @Test
    void getProducts_shouldReturnOnlyActiveProducts() {

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-010",
                "BARCODE-018",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        CreateProductRequest secondRequest = new CreateProductRequest(
                "Mechanical Keyboard",
                "RGB keyboard",
                "KEYBOARD-003",
                "BARCODE-019",
                new BigDecimal("800.00"),
                new BigDecimal("1200.00"),
                10,
                category.getId()
        );

        ProductResponse firstProduct =
                productService.createProduct(firstRequest);

        productService.createProduct(secondRequest);

        productService.deactivateProduct(firstProduct.id());

        Page<ProductResponse> response = productService.getProducts(
                null,
                null,
                true,
                PageRequest.of(0, 10)
        );

        assertThat(response.getContent().size()).isEqualTo(1);

        assertThat(response.getContent().get(0).sku())
                .isEqualTo("KEYBOARD-003");
    }

    @Test
    void getProducts_shouldFilterByCategory() {

        CategoryEntity secondCategory = new CategoryEntity();
        secondCategory.setName("Accessories");
        secondCategory.setShop(shop);
        secondCategory.setActive(true);

        entityManager.persist(secondCategory);
        entityManager.flush();

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-011",
                "BARCODE-020",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        CreateProductRequest secondRequest = new CreateProductRequest(
                "USB Cable",
                "USB-C cable",
                "CABLE-001",
                "BARCODE-021",
                new BigDecimal("100.00"),
                new BigDecimal("200.00"),
                30,
                secondCategory.getId()
        );

        productService.createProduct(firstRequest);
        productService.createProduct(secondRequest);

        Page<ProductResponse> response = productService.getProducts(
                null,
                category.getId(),
                false,
                PageRequest.of(0, 10)
        );

        assertThat(response.getContent().size()).isEqualTo(1);
        assertThat(response.getContent().get(0).sku())
                .isEqualTo("MOUSE-011");
        assertThat(response.getContent().get(0).categoryId())
                .isEqualTo(category.getId());
    }

    @Test
    void getProducts_shouldSearchByProductName() {

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-012",
                "BARCODE-022",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        CreateProductRequest secondRequest = new CreateProductRequest(
                "Mechanical Keyboard",
                "RGB keyboard",
                "KEYBOARD-004",
                "BARCODE-023",
                new BigDecimal("800.00"),
                new BigDecimal("1200.00"),
                10,
                category.getId()
        );

        productService.createProduct(firstRequest);
        productService.createProduct(secondRequest);

        Page<ProductResponse> response = productService.getProducts(
                "mouse",
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(response.getContent().size()).isEqualTo(1);
        assertThat(response.getContent().get(0).name())
                .isEqualTo("Wireless Mouse");
    }

    @Test
    void getProducts_shouldSearchBySku() {

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-013",
                "BARCODE-024",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        CreateProductRequest secondRequest = new CreateProductRequest(
                "Mechanical Keyboard",
                "RGB keyboard",
                "KEYBOARD-005",
                "BARCODE-025",
                new BigDecimal("800.00"),
                new BigDecimal("1200.00"),
                10,
                category.getId()
        );

        productService.createProduct(firstRequest);
        productService.createProduct(secondRequest);

        Page<ProductResponse> response = productService.getProducts(
                "mouse-013",
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(response.getContent().size()).isEqualTo(1);
        assertThat(response.getContent().get(0).sku())
                .isEqualTo("MOUSE-013");
    }

    @Test
    void getProducts_withCombinedFilters_shouldReturnMatchingProducts() {

        CategoryEntity secondCategory = new CategoryEntity();
        secondCategory.setName("Accessories");
        secondCategory.setShop(shop);
        secondCategory.setActive(true);

        entityManager.persist(secondCategory);
        entityManager.flush();

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-014",
                "BARCODE-026",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        CreateProductRequest secondRequest = new CreateProductRequest(
                "Wireless Keyboard",
                "Bluetooth keyboard",
                "KEYBOARD-006",
                "BARCODE-027",
                new BigDecimal("800.00"),
                new BigDecimal("1200.00"),
                10,
                category.getId()
        );

        CreateProductRequest thirdRequest = new CreateProductRequest(
                "Wireless Headphones",
                "Bluetooth headphones",
                "HEADPHONE-001",
                "BARCODE-028",
                new BigDecimal("1000.00"),
                new BigDecimal("1500.00"),
                5,
                secondCategory.getId()
        );

        ProductResponse mouse = productService.createProduct(firstRequest);
        productService.createProduct(secondRequest);
        productService.createProduct(thirdRequest);

        productService.deactivateProduct(mouse.id());

        Page<ProductResponse> response = productService.getProducts(
                "wireless",
                category.getId(),
                true,
                PageRequest.of(0, 10)
        );

        assertThat(response.getContent().size()).isEqualTo(1);
        assertThat(response.getContent().get(0).sku())
                .isEqualTo("KEYBOARD-006");
    }

    @Test
    void getProducts_shouldExcludeProductsFromOtherShops() {

        // Create a product for the current shop.
        CreateProductRequest currentShopRequest = new CreateProductRequest(
                "Current Shop Mouse",
                "Mouse belonging to current shop",
                "MOUSE-015",
                "BARCODE-029",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        productService.createProduct(currentShopRequest);

        // Create another shop.
        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-002");
        anotherShop.setName("Another Retail Store");
        anotherShop.setPhone("9876543211");
        anotherShop.setAddress("Another Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        // Create a category belonging to the other shop.
        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Electronics");
        anotherCategory.setShop(anotherShop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        // Directly save a product for the other shop.
        ProductEntity anotherProduct = new ProductEntity();
        anotherProduct.setShop(anotherShop);
        anotherProduct.setCategory(anotherCategory);
        anotherProduct.setName("Other Shop Keyboard");
        anotherProduct.setSku("KEYBOARD-007");
        anotherProduct.setPurchasePrice(new BigDecimal("800.00"));
        anotherProduct.setSellingPrice(new BigDecimal("1200.00"));
        anotherProduct.setStockQuantity(10);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        // Fetch products using the current user's shop.
        Page<ProductResponse> response = productService.getProducts(
                null,
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(response.getContent().size()).isEqualTo(1);
        assertThat(response.getContent().get(0).sku())
                .isEqualTo("MOUSE-015");
    }

    @Test
    void getProducts_withBlankSearch_shouldReturnAllProducts() {

        CreateProductRequest firstRequest = new CreateProductRequest(
                "Wireless Mouse",
                "Bluetooth mouse",
                "MOUSE-016",
                "BARCODE-030",
                new BigDecimal("400.00"),
                new BigDecimal("600.00"),
                20,
                category.getId()
        );

        CreateProductRequest secondRequest = new CreateProductRequest(
                "Mechanical Keyboard",
                "RGB keyboard",
                "KEYBOARD-008",
                "BARCODE-031",
                new BigDecimal("800.00"),
                new BigDecimal("1200.00"),
                10,
                category.getId()
        );

        productService.createProduct(firstRequest);
        productService.createProduct(secondRequest);

        Page<ProductResponse> response = productService.getProducts(
                "   ",
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(response.getContent().size()).isEqualTo(2);
    }

    @Test
    void getProducts_shouldReturnCorrectPaginationMetadata() {

        for (int i = 1; i <= 3; i++) {
            CreateProductRequest request = new CreateProductRequest(
                    "Product " + i,
                    "Test product",
                    "SKU-" + i,
                    "BARCODE-" + i,
                    new BigDecimal("100.00"),
                    new BigDecimal("150.00"),
                    10,
                    category.getId()
            );

            productService.createProduct(request);
        }

        Page<ProductResponse> response = productService.getProducts(
                null,
                null,
                false,
                PageRequest.of(0, 2)
        );

        assertThat(response.getContent().size()).isEqualTo(2);
        assertThat(response.getTotalElements()).isEqualTo(3);
        assertThat(response.getTotalPages()).isEqualTo(2);
        assertThat(response.getNumber()).isEqualTo(0);
        assertThat(response.getSize()).isEqualTo(2);
        assertThat(response.isFirst()).isTrue();
        assertThat(response.isLast()).isFalse();
    }

    @Test
    void updateProduct_fromAnotherShop_shouldThrowException() {

        // Create another shop.
        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-003");
        anotherShop.setName("Third Retail Store");
        anotherShop.setPhone("9876543212");
        anotherShop.setAddress("Third Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        // Create a category for that shop.
        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Electronics");
        anotherCategory.setShop(anotherShop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        // Create a product directly for that shop.
        ProductEntity anotherProduct = new ProductEntity();
        anotherProduct.setShop(anotherShop);
        anotherProduct.setCategory(anotherCategory);
        anotherProduct.setName("Other Shop Mouse");
        anotherProduct.setSku("MOUSE-017");
        anotherProduct.setPurchasePrice(new BigDecimal("400.00"));
        anotherProduct.setSellingPrice(new BigDecimal("600.00"));
        anotherProduct.setStockQuantity(20);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        UpdateProductRequest updateRequest = new UpdateProductRequest(
                "Updated Mouse",
                "Updated description",
                "MOUSE-017",
                "BARCODE-032",
                new BigDecimal("450.00"),
                new BigDecimal("650.00"),
                30,
                category.getId()
        );

        assertThatThrownBy(() ->
                productService.updateProduct(
                        anotherProduct.getId(),
                        updateRequest
                )
        ).isInstanceOf(ApiException.class);

        entityManager.clear();

        ProductEntity unchangedProduct = entityManager.find(
                ProductEntity.class,
                anotherProduct.getId()
        );

        assertThat(unchangedProduct.getName()).isEqualTo("Other Shop Mouse");
        assertThat(unchangedProduct.getStockQuantity()).isEqualTo(20);
    }

}