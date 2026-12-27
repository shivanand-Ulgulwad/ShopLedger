package com.shopledger.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.shopledger.billing.enums.InvoiceStatus;
import com.shopledger.billing.enums.PaymentStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class InvoiceResponse {

    private Long id;

    private String invoiceNumber;

    private LocalDate invoiceDate;

    private BigDecimal subtotal;

    private BigDecimal discountAmount;

    private BigDecimal cgstAmount;

    private BigDecimal sgstAmount;

    private BigDecimal igstAmount;

    private BigDecimal totalTax;

    private BigDecimal grandTotal;

    private BigDecimal amountPaid;

    private BigDecimal balanceDue;

    private InvoiceStatus invoiceStatus;

    private PaymentStatus paymentStatus;

    private List<InvoiceItemResponse> items;

    private List<PaymentResponse> payments;

    private Instant createdAt;
}
