package com.shopledger.inventory.controller;

import com.shopledger.inventory.dto.InventoryMovementResponse;
import com.shopledger.inventory.dto.StockAdjustmentRequest;
import com.shopledger.inventory.dto.StockMovementRequest;
import com.shopledger.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/stock-in")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<InventoryMovementResponse> stockIn(
            @Valid @RequestBody StockMovementRequest request
    ) {
        InventoryMovementResponse response = inventoryService.stockIn(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/stock-out")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<InventoryMovementResponse> stockOut(
            @Valid @RequestBody StockMovementRequest request
    ) {
        InventoryMovementResponse response = inventoryService.stockOut(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<InventoryMovementResponse> adjustStock(
            @Valid @RequestBody StockAdjustmentRequest request
    ) {
        InventoryMovementResponse response = inventoryService.adjustStock(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/products/{productId}/history")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'CASHIER')")
    public ResponseEntity<List<InventoryMovementResponse>> getMovementHistory(
            @PathVariable Long productId
    ) {
        List<InventoryMovementResponse> history =
                inventoryService.getMovementHistory(productId);

        return ResponseEntity.ok(history);
    }

}
