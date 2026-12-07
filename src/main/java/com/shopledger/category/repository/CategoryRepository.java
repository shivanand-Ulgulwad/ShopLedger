
package com.shopledger.category.repository;

import com.shopledger.category.entity.CategoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    List<CategoryEntity> findAllByShop_IdOrderByNameAsc(Long shopId);

    Optional<CategoryEntity> findByIdAndShop_Id(Long id, Long shopId);

    boolean existsByShop_IdAndNameIgnoreCase(Long shopId, String name);

    boolean existsByShop_IdAndNameIgnoreCaseAndIdNot(
            Long shopId,
            String name,
            Long id
    );

    Page<CategoryEntity> findAllByShop_Id(Long shopId, Pageable pageable);

    Page<CategoryEntity> findAllByShop_IdAndActiveTrue(
            Long shopId, Pageable pageable);

    Optional<CategoryEntity> findByIdAndShop_IdAndActiveTrue(
            Long id,
            Long shopId
    );
}
