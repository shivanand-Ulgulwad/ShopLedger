
package com.shopledger.product.repository;

import com.shopledger.product.entity.ProductEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    Optional<ProductEntity> findByIdAndShop_Id(Long id, Long shopId);

    boolean existsByShop_IdAndSkuIgnoreCase(Long shopId, String sku);

    boolean existsByShop_IdAndSkuIgnoreCaseAndIdNot(
            Long shopId,
            String sku,
            Long id
    );

    Page<ProductEntity> findAllByShop_Id(
            Long shopId,
            Pageable pageable
    );

    Page<ProductEntity> findAllByShop_IdAndActiveTrue(
            Long shopId,
            Pageable pageable
    );

    @Query("""
        SELECT p FROM ProductEntity p
        WHERE p.shop.id = :shopId
        AND (:activeOnly = false OR p.active = true)
        AND (:categoryId IS NULL OR p.category.id = :categoryId)
        AND (
            :search IS NULL
            OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        """)
    Page<ProductEntity> searchProducts(
            @Param("shopId") Long shopId,
            @Param("search") String search,
            @Param("categoryId") Long categoryId,
            @Param("activeOnly") boolean activeOnly,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT p FROM ProductEntity p
    WHERE p.id = :productId
    AND p.shop.id = :shopId
    """)
    Optional<ProductEntity> findByIdAndShopIdWithLock(
            @Param("productId") Long productId,
            @Param("shopId") Long shopId
    );
}
