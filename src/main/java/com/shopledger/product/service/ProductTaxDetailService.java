
package com.shopledger.product.service;

import com.shopledger.product.dto.ProductTaxDetailRequest;
import com.shopledger.product.entity.ProductTaxDetailEntity;

public interface ProductTaxDetailService {

    ProductTaxDetailEntity createTaxDetails(
            ProductTaxDetailRequest request
    );

    ProductTaxDetailEntity getTaxDetails(Long productId);

    ProductTaxDetailEntity updateTaxDetails(
            Long productId,
            ProductTaxDetailRequest request
    );
}

