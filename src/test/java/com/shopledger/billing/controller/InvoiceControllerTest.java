package com.shopledger.billing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopledger.billing.dto.InvoiceResponse;
import com.shopledger.billing.enums.InvoiceStatus;
import com.shopledger.billing.enums.PaymentStatus;
import com.shopledger.billing.service.BillingService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InvoiceController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class InvoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BillingService billingService;

    @Test
    void getInvoice_shouldReturnInvoiceSuccessfully() throws Exception {

        // Arrange
        Long invoiceId = 500L;

        InvoiceResponse response = new InvoiceResponse();
        response.setId(invoiceId);
        response.setInvoiceNumber("INV-2026-001");
        response.setInvoiceDate(LocalDate.of(2026, 12, 31));
        response.setSubtotal(new BigDecimal("1000.00"));
        response.setGrandTotal(new BigDecimal("1180.00"));
        response.setAmountPaid(BigDecimal.ZERO);
        response.setBalanceDue(new BigDecimal("1180.00"));
        response.setInvoiceStatus(InvoiceStatus.COMPLETED);
        response.setPaymentStatus(PaymentStatus.UNPAID);
        response.setItems(List.of());
        response.setPayments(List.of());

        when(billingService.getInvoice(invoiceId))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/v1/invoices/{id}", invoiceId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(500))
                .andExpect(jsonPath("$.invoiceNumber").value("INV-2026-001"))
                .andExpect(jsonPath("$.subtotal").value(1000.00))
                .andExpect(jsonPath("$.grandTotal").value(1180.00))
                .andExpect(jsonPath("$.paymentStatus").value("UNPAID"))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.payments").isArray());

        verify(billingService).getInvoice(invoiceId);
    }

    @Test
    void getInvoice_shouldReturn404WhenInvoiceDoesNotExist() throws Exception {

        // Arrange
        Long invoiceId = 999L;

        when(billingService.getInvoice(invoiceId))
                .thenThrow(new ApiException(
                        HttpStatus.NOT_FOUND,
                        "INVOICE_NOT_FOUND",
                        "Invoice not found"
                ));

        // Act & Assert
        mockMvc.perform(get("/api/v1/invoices/{id}", invoiceId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("INVOICE_NOT_FOUND"));

        verify(billingService).getInvoice(invoiceId);
    }


}