
package com.shopledger.billing.repository;

import com.shopledger.billing.entity.InvoiceEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {

    Optional<InvoiceEntity> findByIdAndShop_Id(Long id, Long shopId);

    List<InvoiceEntity> findAllByShop_IdOrderByInvoiceDateDesc(Long shopId);

    boolean existsByShop_IdAndInvoiceNumber(Long shopId, String invoiceNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i
            FROM InvoiceEntity i
            WHERE i.id = :invoiceId
            AND i.shop.id = :shopId
            """)
    Optional<InvoiceEntity> findByIdAndShopIdForUpdate(
            @Param("invoiceId") Long invoiceId,
            @Param("shopId") Long shopId
    );
}
