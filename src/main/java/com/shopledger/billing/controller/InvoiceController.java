
package com.shopledger.billing.controller;

import com.shopledger.billing.dto.InvoiceResponse;
import com.shopledger.billing.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final BillingService billingService;

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponse> getInvoice(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                billingService.getInvoice(id)
        );
    }
}
