package com.shopledger.billing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopledger.billing.dto.InvoiceResponse;
import com.shopledger.billing.dto.PaymentRequest;
import com.shopledger.billing.dto.PaymentResponse;
import com.shopledger.billing.enums.InvoiceStatus;
import com.shopledger.billing.enums.PaymentMethod;
import com.shopledger.billing.enums.PaymentStatus;
import com.shopledger.billing.service.BillingService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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


    @Test
    void recordPayment_shouldReturnPaymentSuccessfully() throws Exception {

        // Arrange
        Long invoiceId = 500L;

        PaymentResponse response = new PaymentResponse();
        response.setId(1L);
        response.setInvoiceId(invoiceId);
        response.setInvoiceNumber("INV-2026-001");
        response.setAmount(new BigDecimal("500.00"));
        response.setPaymentMethod(PaymentMethod.UPI);
        response.setReferenceNumber("UPI-REF-001");
        response.setNotes("Partial payment");

        when(billingService.recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        )).thenReturn(response);

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setPaymentMethod(PaymentMethod.UPI);
        request.setReferenceNumber("UPI-REF-001");
        request.setNotes("Partial payment");

        String requestBody = objectMapper.writeValueAsString(request);

        // Act & Assert
        mockMvc.perform(post("/api/v1/invoices/{id}/payments", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.invoiceId").value(500))
                .andExpect(jsonPath("$.invoiceNumber").value("INV-2026-001"))
                .andExpect(jsonPath("$.amount").value(500.00))
                .andExpect(jsonPath("$.paymentMethod").value("UPI"))
                .andExpect(jsonPath("$.referenceNumber").value("UPI-REF-001"))
                .andExpect(jsonPath("$.notes").value("Partial payment"));

        verify(billingService).recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        );


    }

    @Test
    void recordPayment_shouldReturn400WhenAmountIsZero() throws Exception {

        // Arrange
        PaymentRequest request = new PaymentRequest();
        request.setAmount(BigDecimal.ZERO);
        request.setPaymentMethod(PaymentMethod.UPI);

        String requestBody = objectMapper.writeValueAsString(request);

        // Act & Assert
        mockMvc.perform(post("/api/v1/invoices/{id}/payments", 500L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(billingService);
    }

    @Test
    void recordPayment_shouldReturn400WhenPaymentMethodIsMissing() throws Exception {

        // Arrange
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setReferenceNumber("UPI-REF-001");

        String requestBody = objectMapper.writeValueAsString(request);

        // Act & Assert
        mockMvc.perform(post("/api/v1/invoices/{id}/payments", 500L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(billingService);
    }

    @Test
    void recordPayment_shouldReturn400WhenPaymentExceedsBalance() throws Exception {

        // Arrange
        Long invoiceId = 500L;

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("1500.00"));
        request.setPaymentMethod(PaymentMethod.UPI);

        String requestBody = objectMapper.writeValueAsString(request);

        when(billingService.recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        )).thenThrow(new ApiException(
                HttpStatus.BAD_REQUEST,
                "PAYMENT_EXCEEDS_BALANCE",
                "Payment amount cannot exceed the outstanding balance"
        ));

        // Act & Assert
        mockMvc.perform(post("/api/v1/invoices/{id}/payments", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode")
                        .value("PAYMENT_EXCEEDS_BALANCE"));

        verify(billingService).recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        );
    }

    @Test
    void recordPayment_shouldReturn404WhenInvoiceDoesNotExist() throws Exception {

        // Arrange
        Long invoiceId = 999L;

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setPaymentMethod(PaymentMethod.CASH);

        String requestBody = objectMapper.writeValueAsString(request);

        when(billingService.recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        )).thenThrow(new ApiException(
                HttpStatus.NOT_FOUND,
                "INVOICE_NOT_FOUND",
                "Invoice not found"
        ));

        // Act & Assert
        mockMvc.perform(post("/api/v1/invoices/{id}/payments", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode")
                        .value("INVOICE_NOT_FOUND"));

        verify(billingService).recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        );
    }

    @Test
    void recordPayment_shouldReturn400WhenInvoiceIsCancelled() throws Exception {

        // Arrange
        Long invoiceId = 500L;

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setPaymentMethod(PaymentMethod.UPI);

        String requestBody = objectMapper.writeValueAsString(request);

        when(billingService.recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        )).thenThrow(new ApiException(
                HttpStatus.BAD_REQUEST,
                "INVOICE_CANCELLED",
                "Cannot record payment for a cancelled invoice"
        ));

        // Act & Assert
        mockMvc.perform(post("/api/v1/invoices/{id}/payments", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode")
                        .value("INVOICE_CANCELLED"));

        verify(billingService).recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        );
    }

    @Test
    void recordPayment_shouldPassCorrectRequestToBillingService() throws Exception {

        // Arrange
        Long invoiceId = 500L;

        PaymentResponse response = new PaymentResponse();
        response.setId(10L);
        response.setInvoiceId(invoiceId);
        response.setAmount(new BigDecimal("750.00"));
        response.setPaymentMethod(PaymentMethod.UPI);

        when(billingService.recordPayment(
                eq(invoiceId),
                any(PaymentRequest.class)
        )).thenReturn(response);

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("750.00"));
        request.setPaymentMethod(PaymentMethod.UPI);
        request.setReferenceNumber("UPI-REF-010");
        request.setNotes("Second installment");

        String requestBody = objectMapper.writeValueAsString(request);

        // Act
        mockMvc.perform(post("/api/v1/invoices/{id}/payments", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());

        // Assert
        ArgumentCaptor<PaymentRequest> captor =
                ArgumentCaptor.forClass(PaymentRequest.class);

        verify(billingService).recordPayment(eq(invoiceId), captor.capture());

        PaymentRequest capturedRequest = captor.getValue();

        assertEquals(0, new BigDecimal("750.00")
                .compareTo(capturedRequest.getAmount()));

        assertEquals(PaymentMethod.UPI, capturedRequest.getPaymentMethod());
        assertEquals("UPI-REF-010", capturedRequest.getReferenceNumber());
        assertEquals("Second installment", capturedRequest.getNotes());
    }



}