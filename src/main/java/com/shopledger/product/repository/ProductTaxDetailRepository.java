package com.shopledger.product.repository;

import com.shopledger.product.entity.ProductTaxDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductTaxDetailRepository extends JpaRepository<ProductTaxDetailEntity, Long> {
    Optional<ProductTaxDetailEntity> findByProduct_IdAndProduct_Shop_Id(
            Long productId,
            Long shopId
    );
}
