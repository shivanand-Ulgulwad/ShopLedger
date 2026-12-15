package com.shopledger.inventory.service;

import com.shopledger.inventory.dto.InventoryMovementResponse;
import com.shopledger.inventory.dto.StockAdjustmentRequest;
import com.shopledger.inventory.dto.StockMovementRequest;

import java.util.List;

public interface InventoryService {

    InventoryMovementResponse stockIn(StockMovementRequest request);

    InventoryMovementResponse stockOut(StockMovementRequest request);

    InventoryMovementResponse adjustStock(StockAdjustmentRequest request);

    List<InventoryMovementResponse> getMovementHistory(Long productId);
}