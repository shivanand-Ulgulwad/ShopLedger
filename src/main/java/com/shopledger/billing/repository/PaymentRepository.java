
package com.shopledger.billing.repository;

import com.shopledger.billing.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {

    List<PaymentEntity> findAllByInvoice_IdAndInvoice_Shop_IdOrderByPaidAtAsc(
            Long invoiceId,
            Long shopId
    );
}
