package com.shopledger.inventory.service.impl;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.inventory.dto.InventoryMovementResponse;
import com.shopledger.inventory.dto.StockMovementRequest;
import com.shopledger.inventory.entity.InventoryMovementEntity;
import com.shopledger.inventory.entity.InventoryMovementType;
import com.shopledger.inventory.repository.InventoryMovementRepository;
import com.shopledger.inventory.service.InventoryService;
import com.shopledger.product.entity.ProductEntity;
import com.shopledger.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {
    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public InventoryMovementResponse stockIn(StockMovementRequest request) {

        Long shopId = currentUserService.getCurrentShopId();

        ProductEntity product = productRepository.findByIdAndShopIdWithLock(
                request.getProductId(),
                shopId
        ).orElseThrow(() ->
                new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product not found"
                )
        );

        if (!product.isActive()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "PRODUCT_INACTIVE",
                    "Cannot update stock for an inactive product"
            );

        }

        int previousStock = product.getStockQuantity();
        int newStock = Math.addExact(previousStock, request.getQuantity());

        product.setStockQuantity(newStock);

        InventoryMovementEntity movement = new InventoryMovementEntity();
        movement.setShop(product.getShop());
        movement.setProduct(product);
        movement.setMovementType(InventoryMovementType.IN);
        movement.setQuantity(request.getQuantity());
        movement.setPreviousStock(previousStock);
        movement.setNewStock(newStock);
        movement.setReason(request.getReason());

        InventoryMovementEntity savedMovement =
                inventoryMovementRepository.save(movement);

        return mapToResponse(savedMovement);
    }



    private InventoryMovementResponse mapToResponse(
            InventoryMovementEntity movement
    ) {
        InventoryMovementResponse response = new InventoryMovementResponse();

        response.setId(movement.getId());
        response.setProductId(movement.getProduct().getId());
        response.setProductName(movement.getProduct().getName());
        response.setMovementType(movement.getMovementType());
        response.setQuantity(movement.getQuantity());
        response.setPreviousStock(movement.getPreviousStock());
        response.setNewStock(movement.getNewStock());
        response.setReason(movement.getReason());
        response.setCreatedAt(movement.getCreatedAt());

        return response;
    }
}
