
package com.shopledger.user.repository;

import com.shopledger.user.entity.UserEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    boolean existsByShop_IdAndEmailIgnoreCase(Long shopId, String email);

    Optional<UserEntity> findByShop_ShopCodeAndEmailIgnoreCase(
            String shopCode,
            String email
    );

    Optional<UserEntity> findByIdAndShop_Id(Long userId, Long shopId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "shop")
    @Query("""
            SELECT u
            FROM UserEntity u
            WHERE UPPER(u.shop.shopCode) = UPPER(:shopCode)
            AND UPPER(u.email) = UPPER(:email)
            """)
    Optional<UserEntity> findForLogin(
            @Param("shopCode") String shopCode,
            @Param("email") String email
    );

    @EntityGraph(attributePaths = "shop")
    Optional<UserEntity> findWithShopById(Long id);
}
