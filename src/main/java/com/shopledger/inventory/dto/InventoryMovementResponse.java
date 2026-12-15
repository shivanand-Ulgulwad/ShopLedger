package com.shopledger.inventory.dto;

import com.shopledger.inventory.entity.InventoryMovementType;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class InventoryMovementResponse {
    private Long id;
    private Long productId;
    private String productName;
    private InventoryMovementType movementType;
    private Integer quantity;
    private Integer previousStock;
    private Integer newStock;
    private String reason;
    private Instant createdAt;
}
