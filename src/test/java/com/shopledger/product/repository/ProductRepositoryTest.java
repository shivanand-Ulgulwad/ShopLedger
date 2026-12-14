
package com.shopledger.product.repository;

import com.shopledger.product.entity.ProductEntity;
import com.shopledger.category.entity.CategoryEntity;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.testsupport.AbstractMySqlIntegrationTest;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ProductRepositoryTest extends AbstractMySqlIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private EntityManager entityManager;

    private ShopEntity shop;
    private CategoryEntity category;
    private ProductEntity product;

    @BeforeEach
    void setUp() {

        shop = new ShopEntity();

        shop.setShopCode("TEST-SHOP-001");
        shop.setName("Test Electronics Store");
        shop.setPhone("9876543210");
        shop.setAddress("Test Address");
        shop.setActive(true);

        entityManager.persist(shop);
        entityManager.flush();
        entityManager.clear();


        category = new CategoryEntity();
        category.setName("Electronics");
        category.setShop(shop);
        category.setActive(true);

        entityManager.persist(category);
        entityManager.flush();
        entityManager.clear();

        product = new ProductEntity();
        product.setShop(shop);
        product.setCategory(category);
        product.setName("Wireless Mouse");
        product.setSku("MOUSE-001");
        product.setPurchasePrice(new BigDecimal("400.00"));
        product.setSellingPrice(new BigDecimal("600.00"));
        product.setStockQuantity(20);
        product.setActive(true);

        entityManager.persist(product);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void saveProduct_shouldPersistAndGenerateId() {

        assertThat(product.getId()).isNotNull();

        ProductEntity savedProduct = productRepository
                .findById(product.getId())
                .orElseThrow();

        assertThat(savedProduct.getName()).isEqualTo("Wireless Mouse");
        assertThat(savedProduct.getSku()).isEqualTo("MOUSE-001");
        assertThat(savedProduct.getSellingPrice())
                .isEqualByComparingTo("600.00");
        assertThat(savedProduct.getShop().getId())
                .isEqualTo(shop.getId());
        assertThat(savedProduct.getCategory().getId())
                .isEqualTo(category.getId());
    }

    @Test
    void saveProduct_withDuplicateSkuInSameShop_shouldThrowException() {

        ProductEntity duplicateProduct = new ProductEntity();

        duplicateProduct.setShop(shop);
        duplicateProduct.setCategory(category);
        duplicateProduct.setName("Gaming Mouse");
        duplicateProduct.setSku("MOUSE-001");
        duplicateProduct.setPurchasePrice(new BigDecimal("500.00"));
        duplicateProduct.setSellingPrice(new BigDecimal("800.00"));
        duplicateProduct.setStockQuantity(10);
        duplicateProduct.setActive(true);

        assertThatThrownBy(() -> {
            entityManager.persist(duplicateProduct);
            entityManager.flush();
        })
                .isInstanceOf(org.hibernate.exception.ConstraintViolationException.class);
    }

    @Test
    void saveProduct_withSameSkuInDifferentShops_shouldSucceed() {

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-002");
        anotherShop.setName("Another Electronics Store");
        anotherShop.setPhone("9876543211");
        anotherShop.setAddress("Another Test Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Electronics");
        anotherCategory.setShop(anotherShop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        ProductEntity anotherProduct = new ProductEntity();
        anotherProduct.setShop(anotherShop);
        anotherProduct.setCategory(anotherCategory);
        anotherProduct.setName("Gaming Mouse");
        anotherProduct.setSku("MOUSE-001"); // Same SKU as the first shop
        anotherProduct.setPurchasePrice(new BigDecimal("500.00"));
        anotherProduct.setSellingPrice(new BigDecimal("800.00"));
        anotherProduct.setStockQuantity(10);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        assertThat(anotherProduct.getId()).isNotNull();
    }

    @Test
    void findByIdAndShopId_withCorrectShop_shouldReturnProduct() {

        ProductEntity foundProduct = productRepository
                .findByIdAndShop_Id(product.getId(), shop.getId())
                .orElseThrow();

        assertThat(foundProduct.getId()).isEqualTo(product.getId());
        assertThat(foundProduct.getShop().getId()).isEqualTo(shop.getId());
    }

    @Test
    void findByIdAndShopId_withWrongShop_shouldReturnEmpty() {

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-003");
        anotherShop.setName("Another Store");
        anotherShop.setPhone("9876543212");
        anotherShop.setAddress("Another Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        assertThat(productRepository.findByIdAndShop_Id(
                product.getId(),
                anotherShop.getId()
        )).isEmpty();
    }

    @Test
    void findAllByShopId_shouldReturnOnlyProductsOfRequestedShop() {

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-006");
        anotherShop.setName("Another Retail Store");
        anotherShop.setPhone("9876543215");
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
        anotherProduct.setSku("SHIRT-001");
        anotherProduct.setPurchasePrice(new BigDecimal("200.00"));
        anotherProduct.setSellingPrice(new BigDecimal("350.00"));
        anotherProduct.setStockQuantity(10);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        Page<ProductEntity> result = productRepository.findAllByShop_Id(
                shop.getId(),
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent())
                .hasSize(1)
                .extracting(ProductEntity::getSku)
                .containsExactly("MOUSE-001");
    }

    @Test
    void findAllByShopIdAndActiveTrue_shouldReturnOnlyActiveProducts() {

        ProductEntity inactiveProduct = new ProductEntity();

        inactiveProduct.setShop(shop);
        inactiveProduct.setCategory(category);
        inactiveProduct.setName("Old Keyboard");
        inactiveProduct.setSku("KEYBOARD-001");
        inactiveProduct.setPurchasePrice(new BigDecimal("300.00"));
        inactiveProduct.setSellingPrice(new BigDecimal("500.00"));
        inactiveProduct.setStockQuantity(5);
        inactiveProduct.setActive(false);

        entityManager.persist(inactiveProduct);
        entityManager.flush();

        Page<ProductEntity> result = productRepository
                .findAllByShop_IdAndActiveTrue(
                        shop.getId(),
                        PageRequest.of(0, 10)
                );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent())
                .allMatch(ProductEntity::isActive);
    }

    @Test
    void searchProducts_byName_shouldReturnMatchingProducts() {

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                "Wireless",
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName())
                .isEqualTo("Wireless Mouse");
    }

    @Test
    void searchProducts_bySku_shouldReturnMatchingProducts() {

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                "MOUSE-001",
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSku())
                .isEqualTo("MOUSE-001");
    }

    @Test
    void searchProducts_byCategory_shouldReturnOnlyMatchingProducts() {

        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Accessories");
        anotherCategory.setShop(shop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        ProductEntity anotherProduct = new ProductEntity();
        anotherProduct.setShop(shop);
        anotherProduct.setCategory(anotherCategory);
        anotherProduct.setName("USB Cable");
        anotherProduct.setSku("CABLE-001");
        anotherProduct.setPurchasePrice(new BigDecimal("100.00"));
        anotherProduct.setSellingPrice(new BigDecimal("200.00"));
        anotherProduct.setStockQuantity(15);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                null,
                category.getId(),
                false,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getCategory().getId())
                .isEqualTo(category.getId());
    }

    @Test
    void searchProducts_activeOnly_shouldExcludeInactiveProducts() {

        ProductEntity inactiveProduct = new ProductEntity();

        inactiveProduct.setShop(shop);
        inactiveProduct.setCategory(category);
        inactiveProduct.setName("Old Keyboard");
        inactiveProduct.setSku("KEYBOARD-001");
        inactiveProduct.setPurchasePrice(new BigDecimal("300.00"));
        inactiveProduct.setSellingPrice(new BigDecimal("500.00"));
        inactiveProduct.setStockQuantity(5);
        inactiveProduct.setActive(false);

        entityManager.persist(inactiveProduct);
        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                null,
                null,
                true,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent())
                .allMatch(ProductEntity::isActive);
    }

    @Test
    void searchProducts_shouldIgnoreCase() {

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                "WIRELESS",
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName())
                .isEqualTo("Wireless Mouse");
    }

    @Test
    void searchProducts_withMultipleFilters_shouldReturnMatchingProducts() {

        ProductEntity inactiveProduct = new ProductEntity();

        inactiveProduct.setShop(shop);
        inactiveProduct.setCategory(category);
        inactiveProduct.setName("Wireless Keyboard");
        inactiveProduct.setSku("KEYBOARD-002");
        inactiveProduct.setPurchasePrice(new BigDecimal("500.00"));
        inactiveProduct.setSellingPrice(new BigDecimal("900.00"));
        inactiveProduct.setStockQuantity(5);
        inactiveProduct.setActive(false);

        entityManager.persist(inactiveProduct);
        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                "Wireless",
                category.getId(),
                true,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName())
                .isEqualTo("Wireless Mouse");
        assertThat(result.getContent().get(0).isActive()).isTrue();
        assertThat(result.getContent().get(0).getCategory().getId())
                .isEqualTo(category.getId());
    }

    @Test
    void searchProducts_shouldReturnPaginatedResults() {

        for (int i = 1; i <= 5; i++) {
            ProductEntity additionalProduct = new ProductEntity();

            additionalProduct.setShop(shop);
            additionalProduct.setCategory(category);
            additionalProduct.setName("Product " + i);
            additionalProduct.setSku("SKU-" + i);
            additionalProduct.setPurchasePrice(new BigDecimal("100.00"));
            additionalProduct.setSellingPrice(new BigDecimal("200.00"));
            additionalProduct.setStockQuantity(10);
            additionalProduct.setActive(true);

            entityManager.persist(additionalProduct);
        }

        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                null,
                null,
                true,
                PageRequest.of(0, 2)
        );

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(6);
        assertThat(result.getTotalPages()).isEqualTo(3);
        assertThat(result.getNumber()).isZero();
    }

    @Test
    void searchProducts_shouldReturnDifferentRecordsOnDifferentPages() {

        for (int i = 1; i <= 5; i++) {
            ProductEntity additionalProduct = new ProductEntity();

            additionalProduct.setShop(shop);
            additionalProduct.setCategory(category);
            additionalProduct.setName("Product " + i);
            additionalProduct.setSku("SKU-" + i);
            additionalProduct.setPurchasePrice(new BigDecimal("100.00"));
            additionalProduct.setSellingPrice(new BigDecimal("200.00"));
            additionalProduct.setStockQuantity(10);
            additionalProduct.setActive(true);

            entityManager.persist(additionalProduct);
        }

        entityManager.flush();

        Page<ProductEntity> firstPage = productRepository.searchProducts(
                shop.getId(), null, null, true,
                PageRequest.of(0, 2, Sort.by("id").ascending())
        );

        Page<ProductEntity> secondPage = productRepository.searchProducts(
                shop.getId(), null, null, true,
                PageRequest.of(1, 2, Sort.by("id").ascending())
        );

        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(secondPage.getContent()).hasSize(2);

        assertThat(firstPage.getContent())
                .extracting(ProductEntity::getId)
                .doesNotContainAnyElementsOf(
                        secondPage.getContent().stream()
                                .map(ProductEntity::getId)
                                .toList()
                );
    }

    @Test
    void searchProducts_shouldSortByNameAscending() {

        for (String name : List.of("Keyboard", "Monitor", "Adapter")) {
            ProductEntity additionalProduct = new ProductEntity();

            additionalProduct.setShop(shop);
            additionalProduct.setCategory(category);
            additionalProduct.setName(name);
            additionalProduct.setSku(name.toUpperCase());
            additionalProduct.setPurchasePrice(new BigDecimal("100.00"));
            additionalProduct.setSellingPrice(new BigDecimal("200.00"));
            additionalProduct.setStockQuantity(10);
            additionalProduct.setActive(true);

            entityManager.persist(additionalProduct);
        }

        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                null,
                null,
                true,
                PageRequest.of(0, 10, Sort.by("name").ascending())
        );

        assertThat(result.getContent())
                .extracting(ProductEntity::getName)
                .containsExactly(
                        "Adapter",
                        "Keyboard",
                        "Monitor",
                        "Wireless Mouse"
                );
    }

    @Test
    void searchProducts_shouldSortByNameDescending() {

        for (String name : List.of("Keyboard", "Monitor", "Adapter")) {
            ProductEntity additionalProduct = new ProductEntity();

            additionalProduct.setShop(shop);
            additionalProduct.setCategory(category);
            additionalProduct.setName(name);
            additionalProduct.setSku(name.toUpperCase());
            additionalProduct.setPurchasePrice(new BigDecimal("100.00"));
            additionalProduct.setSellingPrice(new BigDecimal("200.00"));
            additionalProduct.setStockQuantity(10);
            additionalProduct.setActive(true);

            entityManager.persist(additionalProduct);
        }

        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                null,
                null,
                true,
                PageRequest.of(0, 10, Sort.by("name").descending())
        );

        assertThat(result.getContent())
                .extracting(ProductEntity::getName)
                .containsExactly(
                        "Wireless Mouse",
                        "Monitor",
                        "Keyboard",
                        "Adapter"
                );
    }

    @Test
    void searchProducts_withNoMatchingResults_shouldReturnEmptyPage() {

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                "NonExistingProduct",
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getTotalPages()).isZero();
    }

    @Test
    void searchProducts_shouldReturnOnlyProductsFromRequestedShop() {

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-004");
        anotherShop.setName("Another Retail Store");
        anotherShop.setPhone("9876543213");
        anotherShop.setAddress("Another Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        CategoryEntity anotherCategory = new CategoryEntity();
        anotherCategory.setName("Electronics");
        anotherCategory.setShop(anotherShop);
        anotherCategory.setActive(true);

        entityManager.persist(anotherCategory);
        entityManager.flush();

        ProductEntity anotherProduct = new ProductEntity();
        anotherProduct.setShop(anotherShop);
        anotherProduct.setCategory(anotherCategory);
        anotherProduct.setName("Wireless Mouse");
        anotherProduct.setSku("MOUSE-002");
        anotherProduct.setPurchasePrice(new BigDecimal("400.00"));
        anotherProduct.setSellingPrice(new BigDecimal("600.00"));
        anotherProduct.setStockQuantity(20);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                "Wireless",
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent())
                .allMatch(p -> p.getShop().getId().equals(shop.getId()));
    }

    @Test
    void searchProducts_withNullSearch_shouldReturnAllMatchingProducts() {

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                null,
                null,
                false,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void searchProducts_withCategoryHavingNoProducts_shouldReturnEmptyPage() {

        CategoryEntity emptyCategory = new CategoryEntity();
        emptyCategory.setName("Furniture");
        emptyCategory.setShop(shop);
        emptyCategory.setActive(true);

        entityManager.persist(emptyCategory);
        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                null,
                emptyCategory.getId(),
                false,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    void searchProducts_withPartialLastPage_shouldReturnCorrectPageMetadata() {

        for (int i = 1; i <= 4; i++) {
            ProductEntity additionalProduct = new ProductEntity();

            additionalProduct.setShop(shop);
            additionalProduct.setCategory(category);
            additionalProduct.setName("Extra Product " + i);
            additionalProduct.setSku("EXTRA-" + i);
            additionalProduct.setPurchasePrice(new BigDecimal("100.00"));
            additionalProduct.setSellingPrice(new BigDecimal("200.00"));
            additionalProduct.setStockQuantity(10);
            additionalProduct.setActive(true);

            entityManager.persist(additionalProduct);
        }

        entityManager.flush();

        Page<ProductEntity> result = productRepository.searchProducts(
                shop.getId(),
                null,
                null,
                true,
                PageRequest.of(2, 2, Sort.by("id").ascending())
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(5);
        assertThat(result.getTotalPages()).isEqualTo(3);
        assertThat(result.isLast()).isTrue();
    }

    @Test
    void existsByShopIdAndSkuIgnoreCase_shouldCheckSkuWithinShop() {

        ShopEntity anotherShop = new ShopEntity();
        anotherShop.setShopCode("TEST-SHOP-005");
        anotherShop.setName("Another Retail Store");
        anotherShop.setPhone("9876543214");
        anotherShop.setAddress("Another Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        assertThat(productRepository.existsByShop_IdAndSkuIgnoreCase(
                shop.getId(),
                "mouse-001"
        )).isTrue();

        assertThat(productRepository.existsByShop_IdAndSkuIgnoreCase(
                shop.getId(),
                "UNKNOWN-SKU"
        )).isFalse();

        assertThat(productRepository.existsByShop_IdAndSkuIgnoreCase(
                anotherShop.getId(),
                "MOUSE-001"
        )).isFalse();
    }

    @Test
    void existsByShopIdAndSkuIgnoreCaseAndIdNot_shouldExcludeCurrentProduct() {

        // The product should not conflict with its own SKU.
        assertThat(productRepository.existsByShop_IdAndSkuIgnoreCaseAndIdNot(
                shop.getId(),
                "mouse-001",
                product.getId()
        )).isFalse();

        // The same SKU should conflict when another product ID is excluded.
        assertThat(productRepository.existsByShop_IdAndSkuIgnoreCaseAndIdNot(
                shop.getId(),
                "MOUSE-001",
                -1L
        )).isTrue();

        // An unknown SKU should not produce a conflict.
        assertThat(productRepository.existsByShop_IdAndSkuIgnoreCaseAndIdNot(
                shop.getId(),
                "UNKNOWN-SKU",
                product.getId()
        )).isFalse();
    }


}
