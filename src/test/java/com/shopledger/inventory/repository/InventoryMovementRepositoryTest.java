
package com.shopledger.inventory.repository;

import com.shopledger.inventory.entity.InventoryMovementEntity;
import com.shopledger.inventory.entity.InventoryMovementType;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class InventoryMovementRepositoryTest extends AbstractMySqlIntegrationTest {

    @Autowired
    private InventoryMovementRepository inventoryMovementRepository;

    @Autowired
    private EntityManager entityManager;

    private ShopEntity shop;
    private CategoryEntity category;
    private ProductEntity product;

    @BeforeEach
    void setUp() {

        shop = new ShopEntity();
        shop.setShopCode("INVENTORY-TEST-001");
        shop.setName("Inventory Test Store");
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
        product.setSku("INV-MOUSE-001");
        product.setPurchasePrice(new BigDecimal("400.00"));
        product.setSellingPrice(new BigDecimal("600.00"));
        product.setStockQuantity(20);
        product.setActive(true);

        entityManager.persist(product);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void saveMovement_shouldPersistAndGenerateId() {

        InventoryMovementEntity movement = new InventoryMovementEntity();

        movement.setShop(shop);
        movement.setProduct(product);
        movement.setMovementType(InventoryMovementType.IN);
        movement.setQuantity(10);
        movement.setPreviousStock(20);
        movement.setNewStock(30);
        movement.setReason("New stock received");

        InventoryMovementEntity savedMovement =
                inventoryMovementRepository.saveAndFlush(movement);

        assertThat(savedMovement.getId()).isNotNull();

        entityManager.clear();

        InventoryMovementEntity foundMovement =
                inventoryMovementRepository.findById(savedMovement.getId())
                        .orElseThrow();

        assertThat(foundMovement.getMovementType())
                .isEqualTo(InventoryMovementType.IN);
        assertThat(foundMovement.getQuantity()).isEqualTo(10);
        assertThat(foundMovement.getPreviousStock()).isEqualTo(20);
        assertThat(foundMovement.getNewStock()).isEqualTo(30);
        assertThat(foundMovement.getReason())
                .isEqualTo("New stock received");
        assertThat(foundMovement.getShop().getId()).isEqualTo(shop.getId());
        assertThat(foundMovement.getProduct().getId()).isEqualTo(product.getId());
    }

    @Test
    void findAllByShopIdAndProductIdOrderByCreatedAtDesc_shouldReturnMatchingMovements() {

        InventoryMovementEntity firstMovement = new InventoryMovementEntity();
        firstMovement.setShop(shop);
        firstMovement.setProduct(product);
        firstMovement.setMovementType(InventoryMovementType.IN);
        firstMovement.setCreatedAt(
                Instant.parse("2026-12-17T10:00:00Z")
        );
        firstMovement.setQuantity(10);
        firstMovement.setPreviousStock(20);
        firstMovement.setNewStock(30);
        firstMovement.setReason("First stock received");

        inventoryMovementRepository.saveAndFlush(firstMovement);

        InventoryMovementEntity secondMovement = new InventoryMovementEntity();
        secondMovement.setShop(shop);
        secondMovement.setProduct(product);
        secondMovement.setMovementType(InventoryMovementType.OUT);
        secondMovement.setCreatedAt(
                Instant.parse("2026-12-17T10:01:00Z")
        );
        secondMovement.setQuantity(5);
        secondMovement.setPreviousStock(30);
        secondMovement.setNewStock(25);
        secondMovement.setReason("Stock sold");

        inventoryMovementRepository.saveAndFlush(secondMovement);

        List<InventoryMovementEntity> movements =
                inventoryMovementRepository
                        .findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc(
                                shop.getId(),
                                product.getId()
                        );

        assertThat(movements).hasSize(2);

        assertThat(movements)
                .extracting(InventoryMovementEntity::getMovementType)
                .containsExactly(
                        InventoryMovementType.OUT,
                        InventoryMovementType.IN
                );
    }

    @Test
    void findAllByShopIdAndProductIdOrderByCreatedAtDesc_shouldNotReturnMovementsFromAnotherShop() {

        InventoryMovementEntity movement = new InventoryMovementEntity();

        movement.setShop(shop);
        movement.setProduct(product);
        movement.setMovementType(InventoryMovementType.IN);
        movement.setQuantity(10);
        movement.setPreviousStock(20);
        movement.setNewStock(30);
        movement.setReason("New stock received");

        inventoryMovementRepository.saveAndFlush(movement);

        Long anotherShopId = shop.getId() + 999;

        List<InventoryMovementEntity> movements =
                inventoryMovementRepository
                        .findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc(
                                anotherShopId,
                                product.getId()
                        );

        assertThat(movements).isEmpty();
    }

    @Test
    void findAllByShopIdAndProductIdOrderByCreatedAtDesc_shouldReturnOnlyMovementsForRequestedProduct() {

        // Create another product in the same shop.
        ProductEntity anotherProduct = new ProductEntity();

        anotherProduct.setShop(shop);
        anotherProduct.setCategory(category);
        anotherProduct.setName("Wireless Keyboard");
        anotherProduct.setSku("INV-KEYBOARD-001");
        anotherProduct.setPurchasePrice(new BigDecimal("700.00"));
        anotherProduct.setSellingPrice(new BigDecimal("1000.00"));
        anotherProduct.setStockQuantity(15);
        anotherProduct.setActive(true);

        entityManager.persist(anotherProduct);
        entityManager.flush();

        // Movement for the original product.
        InventoryMovementEntity firstMovement = new InventoryMovementEntity();
        firstMovement.setShop(shop);
        firstMovement.setProduct(product);
        firstMovement.setMovementType(InventoryMovementType.IN);
        firstMovement.setQuantity(10);
        firstMovement.setPreviousStock(20);
        firstMovement.setNewStock(30);

        inventoryMovementRepository.saveAndFlush(firstMovement);

        // Movement for the second product.
        InventoryMovementEntity secondMovement = new InventoryMovementEntity();
        secondMovement.setShop(shop);
        secondMovement.setProduct(anotherProduct);
        secondMovement.setMovementType(InventoryMovementType.IN);
        secondMovement.setQuantity(5);
        secondMovement.setPreviousStock(15);
        secondMovement.setNewStock(20);

        inventoryMovementRepository.saveAndFlush(secondMovement);

        List<InventoryMovementEntity> movements =
                inventoryMovementRepository
                        .findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc(
                                shop.getId(),
                                product.getId()
                        );

        assertThat(movements)
                .extracting(InventoryMovementEntity::getMovementType)
                .containsExactly(InventoryMovementType.IN);
    }


}
