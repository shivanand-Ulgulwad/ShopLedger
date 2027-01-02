package com.shopledger.billing.service;

import com.shopledger.billing.dto.InvoiceRequest;
import com.shopledger.billing.dto.InvoiceResponse;
import com.shopledger.billing.dto.PaymentRequest;
import com.shopledger.billing.dto.PaymentResponse;

public interface BillingService {

    InvoiceResponse createInvoice(InvoiceRequest request);
    public InvoiceResponse getInvoice(Long invoiceId);
    PaymentResponse recordPayment(Long invoiceId, PaymentRequest request);
}