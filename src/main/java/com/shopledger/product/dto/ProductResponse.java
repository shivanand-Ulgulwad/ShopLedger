
package com.shopledger.product.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(

        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        String sku,
        String barcode,
        BigDecimal purchasePrice,
        BigDecimal sellingPrice,
        Integer stockQuantity,
        boolean active,
        Instant createdAt

) {
}
