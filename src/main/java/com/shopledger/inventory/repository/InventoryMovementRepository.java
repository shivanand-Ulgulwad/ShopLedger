package com.shopledger.inventory.repository;

import com.shopledger.inventory.entity.InventoryMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovementEntity, Long> {

    Optional<InventoryMovementEntity> findByIdAndShop_Id(
            Long id,
            Long shopId
    );

    List<InventoryMovementEntity> findAllByShop_IdAndProduct_Id(
            Long shopId,
            Long productId
    );

    List<InventoryMovementEntity> findAllByShop_IdAndProduct_IdOrderByCreatedAtDesc(
            Long shopId,
            Long productId
    );
}