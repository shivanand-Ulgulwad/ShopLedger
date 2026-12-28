package com.shopledger.inventory.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.inventory.dto.InventoryMovementResponse;
import com.shopledger.inventory.dto.StockAdjustmentRequest;
import com.shopledger.inventory.dto.StockMovementRequest;
import com.shopledger.inventory.entity.InventoryMovementEntity;
import com.shopledger.inventory.entity.InventoryMovementType;
import com.shopledger.inventory.repository.InventoryMovementRepository;
import com.shopledger.product.entity.ProductEntity;
import com.shopledger.product.repository.ProductRepository;
import com.shopledger.inventory.service.impl.InventoryServiceImpl;
import com.shopledger.shop.entity.ShopEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;


import static org.hamcrest.core.IsInstanceOf.any;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryMovementRepository inventoryMovementRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    @Test
    void stockIn_shouldIncreaseStockAndSaveMovement() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ShopEntity shop = new ShopEntity();

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setStockQuantity(50);
        product.setActive(true);

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(productId);
        request.setQuantity(20);
        request.setReason("New stock received");

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.of(product));

        doAnswer(invocation -> {
            InventoryMovementEntity movement = invocation.getArgument(0);
            movement.setId(1L);
            return movement;
        }).when(inventoryMovementRepository)
                .save(ArgumentMatchers.<InventoryMovementEntity>any());

        // Act
        InventoryMovementResponse response = inventoryService.stockIn(request);

        // Assert
        assertEquals(70, product.getStockQuantity());
        assertEquals(50, response.getPreviousStock());
        assertEquals(70, response.getNewStock());
        assertEquals(20, response.getQuantity());
        assertEquals(InventoryMovementType.IN, response.getMovementType());
        assertEquals(productId, response.getProductId());

        verify(inventoryMovementRepository, times(1))
                .save(ArgumentMatchers.<InventoryMovementEntity>any());

    }

    @Test
    void stockIn_shouldThrowException_whenProductIsInactive() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setActive(false);
        product.setStockQuantity(50);

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(productId);
        request.setQuantity(20);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.of(product));

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> inventoryService.stockIn(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());

        assertEquals(50, product.getStockQuantity());

        verify(inventoryMovementRepository, never())
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void stockIn_shouldThrowException_whenProductNotFound() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(productId);
        request.setQuantity(20);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> inventoryService.stockIn(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        verify(inventoryMovementRepository, never())
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void stockOut_shouldDecreaseStockAndSaveMovement() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ShopEntity shop = new ShopEntity();

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setStockQuantity(50);
        product.setActive(true);

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(productId);
        request.setQuantity(15);
        request.setReason("Damaged goods");

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.of(product));

        doAnswer(invocation -> {
            InventoryMovementEntity movement = invocation.getArgument(0);
            movement.setId(2L);
            return movement;
        }).when(inventoryMovementRepository)
                .save(ArgumentMatchers.<InventoryMovementEntity>any());

        // Act
        InventoryMovementResponse response = inventoryService.stockOut(request);

        // Assert
        assertEquals(35, product.getStockQuantity().intValue());
        assertEquals(50, response.getPreviousStock().intValue());
        assertEquals(35, response.getNewStock().intValue());
        assertEquals(15, response.getQuantity().intValue());
        assertEquals(InventoryMovementType.OUT, response.getMovementType());
        assertEquals(productId, response.getProductId());

        verify(inventoryMovementRepository, times(1))
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void stockOut_shouldThrowException_whenStockIsInsufficient() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setStockQuantity(10);
        product.setActive(true);

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(productId);
        request.setQuantity(15);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.of(product));

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> inventoryService.stockOut(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals(10, product.getStockQuantity().intValue());

        verify(inventoryMovementRepository, never())
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void stockOut_shouldThrowException_whenProductIsInactive() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setStockQuantity(50);
        product.setActive(false);

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(productId);
        request.setQuantity(10);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.of(product));

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> inventoryService.stockOut(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals(50, product.getStockQuantity().intValue());

        verify(inventoryMovementRepository, never())
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void stockOut_shouldThrowException_whenProductNotFound() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(productId);
        request.setQuantity(10);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> inventoryService.stockOut(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        verify(inventoryMovementRepository, never())
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void adjustStock_shouldUpdateStockAndSaveMovement() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ShopEntity shop = new ShopEntity();

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setStockQuantity(50);
        product.setActive(true);

        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setProductId(productId);
        request.setNewStock(43);
        request.setReason("Physical stock count correction");

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.of(product));

        doAnswer(invocation -> {
            InventoryMovementEntity movement = invocation.getArgument(0);
            movement.setId(3L);
            return movement;
        }).when(inventoryMovementRepository)
                .save(ArgumentMatchers.<InventoryMovementEntity>any());

        // Act
        InventoryMovementResponse response = inventoryService.adjustStock(request);

        // Assert
        assertEquals(43, product.getStockQuantity().intValue());
        assertEquals(50, response.getPreviousStock().intValue());
        assertEquals(43, response.getNewStock().intValue());
        assertEquals(-7, response.getQuantity().intValue());
        assertEquals(InventoryMovementType.ADJUSTMENT, response.getMovementType());
        assertEquals(productId, response.getProductId());

        verify(inventoryMovementRepository, times(1))
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void adjustStock_shouldThrowException_whenProductIsInactive() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setStockQuantity(50);
        product.setActive(false);

        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setProductId(productId);
        request.setNewStock(40);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.of(product));

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> inventoryService.adjustStock(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals(50, product.getStockQuantity().intValue());

        verify(inventoryMovementRepository, never())
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void adjustStock_shouldThrowException_whenProductNotFound() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setProductId(productId);
        request.setNewStock(40);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShopIdWithLock(productId, shopId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> inventoryService.adjustStock(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        verify(inventoryMovementRepository, never())
                .save(ArgumentMatchers.<InventoryMovementEntity>any());
    }

    @Test
    void getMovementHistory_shouldReturnMovementHistory() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setName("Rice");

        InventoryMovementEntity movement1 = new InventoryMovementEntity();
        movement1.setId(1L);
        movement1.setProduct(product);
        movement1.setMovementType(InventoryMovementType.IN);
        movement1.setQuantity(20);
        movement1.setPreviousStock(30);
        movement1.setNewStock(50);

        InventoryMovementEntity movement2 = new InventoryMovementEntity();
        movement2.setId(2L);
        movement2.setProduct(product);
        movement2.setMovementType(InventoryMovementType.OUT);
        movement2.setQuantity(5);
        movement2.setPreviousStock(50);
        movement2.setNewStock(45);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));

        when(inventoryMovementRepository
                .findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc

(shopId, productId))
                .thenReturn(List.of(movement2, movement1));

        // Act
        List<InventoryMovementResponse> history =
                inventoryService.getMovementHistory(productId);

        // Assert
        assertEquals(2, history.size());

        assertEquals(2L, history.get(0).getId());
        assertEquals(InventoryMovementType.OUT, history.get(0).getMovementType());

        assertEquals(1L, history.get(1).getId());
        assertEquals(InventoryMovementType.IN, history.get(1).getMovementType());

        assertEquals("Rice", history.get(0).getProductName());

        verify(inventoryMovementRepository, times(1))
                .findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc

(shopId, productId);
    }

    @Test
    void getMovementHistory_shouldThrowException_whenProductNotFound() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> inventoryService.getMovementHistory(productId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        verify(inventoryMovementRepository, never())
                .findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc

(
                        shopId,
                        productId
                );
    }

    @Test
    void getMovementHistory_shouldReturnEmptyList_whenNoMovementsExist() {

        // Arrange
        Long shopId = 1L;
        Long productId = 10L;

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setName("Rice");

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));

        when(inventoryMovementRepository
                .findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc

(shopId, productId))
                .thenReturn(List.of());

        // Act
        List<InventoryMovementResponse> history =
                inventoryService.getMovementHistory(productId);

        // Assert
        assertNotNull(history);
        assertTrue(history.isEmpty());

        verify(inventoryMovementRepository, times(1))
                .findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc

(shopId, productId);
    }

}