
package com.shopledger.shop.repository;

import com.shopledger.shop.entity.ShopEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopRepository extends JpaRepository<ShopEntity, Long> {

    Optional<ShopEntity> findByShopCode(String shopCode);

    boolean existsByShopCode(String shopCode);
}
