package com.shopledger.shop.dto;

public record ShopTaxProfileResponse(
        Long id,
        String gstin,
        String stateCode,
        String stateName,
        Boolean registered
) {
}
