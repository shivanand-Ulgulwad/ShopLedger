
package com.shopledger.product.repository;

import com.shopledger.product.entity.ProductEntity;
import com.shopledger.product.entity.ProductTaxDetailEntity;
import com.shopledger.category.entity.CategoryEntity;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.testsupport.AbstractMySqlIntegrationTest;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ProductTaxDetailRepositoryTest extends AbstractMySqlIntegrationTest {

    @Autowired
    private ProductTaxDetailRepository productTaxDetailRepository;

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

        category = new CategoryEntity();
        category.setName("Electronics");
        category.setShop(shop);
        category.setActive(true);

        entityManager.persist(category);
        entityManager.flush();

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
    void shouldSaveProductTaxDetails() {

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();

        taxDetail.setProduct(product);
        taxDetail.setHsnCode("847130");
        taxDetail.setGstRate(new BigDecimal("18.00"));

        ProductTaxDetailEntity saved =
                productTaxDetailRepository.saveAndFlush(taxDetail);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getHsnCode()).isEqualTo("847130");
        assertThat(saved.getGstRate()).isEqualByComparingTo("18.00");
        assertThat(saved.getProduct().getId()).isEqualTo(product.getId());
    }


    @Test
    void shouldFindProductTaxDetailsByProductIdAndShopId() {

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();

        taxDetail.setProduct(product);
        taxDetail.setHsnCode("847130");
        taxDetail.setGstRate(new BigDecimal("18.00"));

        productTaxDetailRepository.saveAndFlush(taxDetail);

        Optional<ProductTaxDetailEntity> result =
                productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(
                        product.getId(),
                        shop.getId()
                );

        assertThat(result).isPresent();
        assertThat(result.get().getHsnCode()).isEqualTo("847130");
    }


    @Test
    void shouldNotFindProductTaxDetailsForAnotherShop() {

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();

        taxDetail.setProduct(product);
        taxDetail.setHsnCode("847130");
        taxDetail.setGstRate(new BigDecimal("18.00"));

        productTaxDetailRepository.saveAndFlush(taxDetail);

        ShopEntity anotherShop = new ShopEntity();

        anotherShop.setShopCode("TEST-SHOP-002");
        anotherShop.setName("Another Electronics Store");
        anotherShop.setPhone("9876543211");
        anotherShop.setAddress("Another Test Address");
        anotherShop.setActive(true);

        entityManager.persist(anotherShop);
        entityManager.flush();

        Optional<ProductTaxDetailEntity> result =
                productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(
                        product.getId(),
                        anotherShop.getId()
                );

        assertThat(result).isEmpty();
    }


    @Test
    void shouldReturnEmptyWhenProductHasNoTaxDetails() {

        Optional<ProductTaxDetailEntity> result =
                productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(
                        product.getId(),
                        shop.getId()
                );

        assertThat(result).isEmpty();
    }




}

