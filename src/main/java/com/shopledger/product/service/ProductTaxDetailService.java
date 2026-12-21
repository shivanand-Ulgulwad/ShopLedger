package com.shopledger.product.service;

import com.shopledger.product.dto.ProductTaxDetailRequest;
import com.shopledger.product.dto.ProductTaxDetailResponse;

public interface ProductTaxDetailService {

    ProductTaxDetailResponse createTaxDetails(
            ProductTaxDetailRequest request
    );

    ProductTaxDetailResponse getTaxDetails(Long productId);

    ProductTaxDetailResponse updateTaxDetails(
            Long productId,
            ProductTaxDetailRequest request
    );
}