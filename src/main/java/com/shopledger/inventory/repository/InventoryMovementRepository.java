package com.shopledger.inventory.repository;

import com.shopledger.inventory.entity.InventoryMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovementEntity, Long> {


    List<InventoryMovementEntity>
    findAllByShop_IdAndProduct_IdOrderByCreatedAtDescIdDesc(
            Long shopId,
            Long productId
    );

}