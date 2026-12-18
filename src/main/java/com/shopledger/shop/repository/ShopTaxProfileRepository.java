package com.shopledger.shop.repository;

import com.shopledger.shop.entity.ShopTaxProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopTaxProfileRepository extends JpaRepository<ShopTaxProfileEntity, Long> {
    Optional<ShopTaxProfileEntity> findByShop_Id(Long shopId);
}
