package com.shopledger.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockAdjustmentRequest {

    @NotNull
    private Long productId;

    @NotNull
    @PositiveOrZero
    private Integer newStock;

    @Size(max = 255)
    private String reason;
}