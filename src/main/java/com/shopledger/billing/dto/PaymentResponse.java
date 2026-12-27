
package com.shopledger.billing.dto;

import com.shopledger.billing.enums.PaymentMethod;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class PaymentResponse {

    private Long id;

    private Long invoiceId;

    private String invoiceNumber;

    private BigDecimal amount;

    private PaymentMethod paymentMethod;

    private String referenceNumber;

    private String notes;

    private Instant paidAt;

    private Instant createdAt;
}
