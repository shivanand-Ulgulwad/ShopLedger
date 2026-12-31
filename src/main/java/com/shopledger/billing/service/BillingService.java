package com.shopledger.billing.service;

import com.shopledger.billing.dto.InvoiceRequest;
import com.shopledger.billing.dto.InvoiceResponse;

public interface BillingService {

    InvoiceResponse createInvoice(InvoiceRequest request);
    public InvoiceResponse getInvoice(Long invoiceId);
}