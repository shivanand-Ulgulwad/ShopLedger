package com.shopledger.product.dto;

import java.math.BigDecimal;

public record ProductTaxDetailResponse(
        Long id,
        Long productId,
        String hsnCode,
        BigDecimal gstRate
) {
}
