package com.shopledger.product.service;

import com.shopledger.product.dto.CreateProductRequest;
import com.shopledger.product.dto.ProductResponse;
import com.shopledger.product.dto.UpdateProductRequest;
import org.springframework.transaction.annotation.Transactional;

public interface ProductService {

    public ProductResponse createProduct(CreateProductRequest request);

    ProductResponse getProductById(Long productId);

    ProductResponse updateProduct(
            Long productId,
            UpdateProductRequest request
    );
}
