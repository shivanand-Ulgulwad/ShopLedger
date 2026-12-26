
package com.shopledger.billing.repository;

import com.shopledger.billing.entity.InvoiceItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItemEntity, Long> {

    List<InvoiceItemEntity> findAllByInvoice_IdAndInvoice_Shop_Id(
            Long invoiceId,
            Long shopId
    );
}
