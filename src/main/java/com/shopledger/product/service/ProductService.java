package com.shopledger.product.service;

import com.shopledger.product.dto.CreateProductRequest;
import com.shopledger.product.dto.ProductResponse;
import com.shopledger.product.dto.UpdateProductRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface ProductService {

    public ProductResponse createProduct(CreateProductRequest request);

    ProductResponse getProductById(Long productId);

    ProductResponse updateProduct(
            Long productId,
            UpdateProductRequest request
    );

    void deactivateProduct(Long productId);

    Page<ProductResponse> getProducts(
            String search,
            Long categoryId,
            boolean activeOnly,
            Pageable pageable
    );
}
