
package com.shopledger.product.repository;

import com.shopledger.product.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    Optional<ProductEntity> findByIdAndShop_Id(Long id, Long shopId);

    boolean existsByShop_IdAndSkuIgnoreCase(Long shopId, String sku);

    boolean existsByShop_IdAndSkuIgnoreCaseAndIdNot(
            Long shopId,
            String sku,
            Long id
    );
}
