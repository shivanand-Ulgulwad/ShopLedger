
package com.shopledger.customer.repository;

import com.shopledger.customer.entity.CustomerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    Optional<CustomerEntity> findByIdAndShop_Id(Long id, Long shopId);

    Page<CustomerEntity> findAllByShop_Id(Long shopId, Pageable pageable);

    Page<CustomerEntity> findAllByShop_IdAndNameContainingIgnoreCase(
            Long shopId,
            String name,
            Pageable pageable
    );

    Optional<CustomerEntity> findByPhoneAndShop_Id(String phone, Long shopId);

    boolean existsByPhoneAndShop_Id(String phone, Long shopId);

    boolean existsByPhoneAndShop_IdAndIdNot(
            String phone,
            Long shopId,
            Long customerId
    );
}

