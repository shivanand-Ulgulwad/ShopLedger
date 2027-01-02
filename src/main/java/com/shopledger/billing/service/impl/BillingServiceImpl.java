package com.shopledger.billing.service.impl;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.billing.dto.*;
import com.shopledger.billing.entity.InvoiceEntity;
import com.shopledger.billing.entity.InvoiceItemEntity;
import com.shopledger.billing.entity.PaymentEntity;
import com.shopledger.billing.enums.InvoiceStatus;
import com.shopledger.billing.enums.PaymentStatus;
import com.shopledger.billing.repository.InvoiceItemRepository;
import com.shopledger.billing.repository.InvoiceRepository;
import com.shopledger.billing.repository.PaymentRepository;
import com.shopledger.billing.service.BillingService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.inventory.dto.StockMovementRequest;
import com.shopledger.inventory.service.InventoryService;
import com.shopledger.product.entity.ProductEntity;
import com.shopledger.product.entity.ProductTaxDetailEntity;
import com.shopledger.product.repository.ProductRepository;
import com.shopledger.product.repository.ProductTaxDetailRepository;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.entity.ShopTaxProfileEntity;
import com.shopledger.shop.repository.ShopRepository;
import com.shopledger.shop.repository.ShopTaxProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final ProductTaxDetailRepository productTaxDetailRepository;
    private final ShopTaxProfileRepository shopTaxProfileRepository;
    private final ShopRepository shopRepository;
    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest request) {
        Long shopId = currentUserService.getCurrentShopId();

        validateInvoiceDate(request.getInvoiceDate());

        InvoiceContext context = loadInvoiceContext(
                shopId,
                request.getPlaceOfSupplyStateCode()
        );

        ShopEntity shop = context.shop();
        boolean interState = context.interState();



        InvoiceEntity invoice = initializeInvoice(
                shop,
                request.getInvoiceDate()
        );

        List<InvoiceItemEntity> invoiceItems = new ArrayList<>();

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalCgst = BigDecimal.ZERO;
        BigDecimal totalSgst = BigDecimal.ZERO;
        BigDecimal totalIgst = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal grandTotal = BigDecimal.ZERO;

        for (InvoiceItemRequest itemRequest : request.getItems()) {

            InvoiceItemEntity item = buildInvoiceItem(
                    itemRequest,
                    invoice,
                    shopId,
                    interState
            );

            invoiceItems.add(item);

            BigDecimal itemSubtotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            subtotal = subtotal.add(itemSubtotal);
            totalDiscount = totalDiscount.add(item.getDiscountAmount());

            totalCgst = totalCgst.add(item.getCgstAmount());
            totalSgst = totalSgst.add(item.getSgstAmount());
            totalIgst = totalIgst.add(item.getIgstAmount());

            BigDecimal itemTax = item.getCgstAmount()
                    .add(item.getSgstAmount())
                    .add(item.getIgstAmount());

            totalTax = totalTax.add(itemTax);
            grandTotal = grandTotal.add(item.getTotalAmount());
        }

        invoice.setSubtotal(subtotal);
        invoice.setDiscountAmount(totalDiscount);

        invoice.setCgstAmount(totalCgst);
        invoice.setSgstAmount(totalSgst);
        invoice.setIgstAmount(totalIgst);
        invoice.setTotalTax(totalTax);

        invoice.setGrandTotal(grandTotal);
        invoice.setBalanceDue(grandTotal);

        invoice = invoiceRepository.save(invoice);

        for (InvoiceItemRequest itemRequest : request.getItems()) {

            StockMovementRequest stockRequest = new StockMovementRequest();

            stockRequest.setProductId(itemRequest.getProductId());
            stockRequest.setQuantity(itemRequest.getQuantity());
            stockRequest.setReason(
                    "Invoice " + invoice.getInvoiceNumber()
            );

            inventoryService.stockOut(stockRequest);
        }

        for (InvoiceItemEntity item : invoiceItems) {
            item.setInvoice(invoice);
        }

        invoiceItems = invoiceItemRepository.saveAll(invoiceItems);

        return mapInvoiceResponse(invoice, invoiceItems, List.of());

    }


    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(Long invoiceId) {

        Long shopId = currentUserService.getCurrentShopId();

        InvoiceEntity invoice = invoiceRepository
                .findByIdAndShop_Id(invoiceId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "INVOICE_NOT_FOUND",
                        "Invoice not found"
                ));

        List<InvoiceItemEntity> invoiceItems = invoiceItemRepository
                .findAllByInvoice_IdAndInvoice_Shop_Id(invoiceId, shopId);

        List<PaymentEntity> payments = paymentRepository
                .findAllByInvoice_IdAndInvoice_Shop_IdOrderByPaidAtAsc(
                        invoiceId,
                        shopId
                );

        return mapInvoiceResponse(invoice, invoiceItems, payments);
    }


    private InvoiceContext loadInvoiceContext(
            Long shopId,
            String placeOfSupplyStateCode
    ) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "SHOP_NOT_FOUND",
                        "Shop not found"
                ));

        ShopTaxProfileEntity taxProfile = shopTaxProfileRepository
                .findByShop_Id(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "SHOP_TAX_PROFILE_NOT_FOUND",
                        "Shop tax profile must be configured before creating invoices"
                ));

        if (!taxProfile.isRegistered()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "SHOP_NOT_REGISTERED",
                    "Shop must have an active GST registration to create GST invoices"
            );
        }

        boolean interState = !taxProfile.getStateCode().trim()
                .equals(placeOfSupplyStateCode.trim());

        return new InvoiceContext(shop, taxProfile, interState);
    }

    private void validateInvoiceDate(LocalDate invoiceDate) {
        if (invoiceDate.isAfter(LocalDate.now())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_INVOICE_DATE",
                    "Invoice date cannot be in the future"
            );
        }
    }

    private InvoiceEntity initializeInvoice(
            ShopEntity shop,
            LocalDate invoiceDate
    ) {
        InvoiceEntity invoice = new InvoiceEntity();

        invoice.setShop(shop);
        invoice.setInvoiceNumber(
                "INV-" + invoiceDate.toString().replace("-", "")
                        + "-" + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase()
        );
        invoice.setInvoiceDate(invoiceDate);

        invoice.setSubtotal(BigDecimal.ZERO);
        invoice.setDiscountAmount(BigDecimal.ZERO);

        invoice.setCgstAmount(BigDecimal.ZERO);
        invoice.setSgstAmount(BigDecimal.ZERO);
        invoice.setIgstAmount(BigDecimal.ZERO);
        invoice.setTotalTax(BigDecimal.ZERO);

        invoice.setGrandTotal(BigDecimal.ZERO);
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setBalanceDue(BigDecimal.ZERO);

        invoice.setInvoiceStatus(InvoiceStatus.COMPLETED);
        invoice.setPaymentStatus(PaymentStatus.UNPAID);

        return invoice;
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal calculateTaxableAmount(
            BigDecimal grossAmount,
            BigDecimal gstRate
    ) {
        BigDecimal divisor = BigDecimal.ONE.add(
                gstRate.divide(
                        new BigDecimal("100"),
                        4,
                        RoundingMode.HALF_UP
                )
        );

        return grossAmount.divide(
                divisor,
                2,
                RoundingMode.HALF_UP
        );
    }

    private InvoiceItemEntity buildInvoiceItem(
            InvoiceItemRequest itemRequest,
            InvoiceEntity invoice,
            Long shopId,
            boolean interState
    ) {
        ProductEntity product = productRepository
                .findByIdAndShop_Id(itemRequest.getProductId(), shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product not found"
                ));

        if (!product.isActive()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "PRODUCT_INACTIVE",
                    "Inactive products cannot be invoiced"
            );
        }

        ProductTaxDetailEntity taxDetail = productTaxDetailRepository
                .findByProduct_IdAndProduct_Shop_Id(product.getId(), shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "PRODUCT_TAX_DETAILS_NOT_FOUND",
                        "GST details are missing for product: " + product.getName()
                ));

        BigDecimal unitPrice = product.getSellingPrice();

        BigDecimal grossAmount = unitPrice.multiply(
                BigDecimal.valueOf(itemRequest.getQuantity())
        ).setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = zeroIfNull(itemRequest.getDiscountAmount());

        if (discount.compareTo(BigDecimal.ZERO) < 0
                || discount.compareTo(grossAmount) > 0) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_DISCOUNT",
                    "Discount must be between zero and the item amount"
            );
        }

        BigDecimal totalAmount = grossAmount.subtract(discount);
        BigDecimal taxableAmount = calculateTaxableAmount(
                totalAmount,
                taxDetail.getGstRate()
        );

        BigDecimal itemTax = totalAmount.subtract(taxableAmount);

        BigDecimal cgst = BigDecimal.ZERO;
        BigDecimal sgst = BigDecimal.ZERO;
        BigDecimal igst = BigDecimal.ZERO;

        if (interState) {
            igst = itemTax;
        } else {
            cgst = itemTax.divide(
                    new BigDecimal("2"), 2, RoundingMode.HALF_UP
            );
            sgst = itemTax.subtract(cgst);
        }

        InvoiceItemEntity invoiceItem = new InvoiceItemEntity();
        invoiceItem.setInvoice(invoice);
        invoiceItem.setProduct(product);
        invoiceItem.setProductName(product.getName());
        invoiceItem.setSku(product.getSku());
        invoiceItem.setHsnCode(taxDetail.getHsnCode());
        invoiceItem.setQuantity(itemRequest.getQuantity());
        invoiceItem.setUnitPrice(unitPrice);
        invoiceItem.setDiscountAmount(discount);
        invoiceItem.setTaxableAmount(taxableAmount);
        invoiceItem.setGstRate(taxDetail.getGstRate());
        invoiceItem.setCgstAmount(cgst);
        invoiceItem.setSgstAmount(sgst);
        invoiceItem.setIgstAmount(igst);
        invoiceItem.setTotalAmount(totalAmount);

        return invoiceItem;
    }

    private InvoiceItemResponse mapInvoiceItem(InvoiceItemEntity item) {
        InvoiceItemResponse response = new InvoiceItemResponse();

        response.setId(item.getId());
        response.setProductId(item.getProduct().getId());
        response.setProductName(item.getProductName());
        response.setSku(item.getSku());
        response.setHsnCode(item.getHsnCode());
        response.setQuantity(item.getQuantity());
        response.setUnitPrice(item.getUnitPrice());
        response.setDiscountAmount(item.getDiscountAmount());
        response.setTaxableAmount(item.getTaxableAmount());
        response.setGstRate(item.getGstRate());
        response.setCgstAmount(item.getCgstAmount());
        response.setSgstAmount(item.getSgstAmount());
        response.setIgstAmount(item.getIgstAmount());
        response.setTotalAmount(item.getTotalAmount());

        return response;
    }


    private InvoiceResponse mapInvoiceResponse(
            InvoiceEntity invoice,
            List<InvoiceItemEntity> invoiceItems,
            List<PaymentEntity> payments
    ) {

        InvoiceResponse response = new InvoiceResponse();

        response.setId(invoice.getId());
        response.setInvoiceNumber(invoice.getInvoiceNumber());
        response.setInvoiceDate(invoice.getInvoiceDate());

        response.setSubtotal(invoice.getSubtotal());
        response.setDiscountAmount(invoice.getDiscountAmount());

        response.setCgstAmount(invoice.getCgstAmount());
        response.setSgstAmount(invoice.getSgstAmount());
        response.setIgstAmount(invoice.getIgstAmount());
        response.setTotalTax(invoice.getTotalTax());

        response.setGrandTotal(invoice.getGrandTotal());
        response.setAmountPaid(invoice.getAmountPaid());
        response.setBalanceDue(invoice.getBalanceDue());

        response.setInvoiceStatus(invoice.getInvoiceStatus());
        response.setPaymentStatus(invoice.getPaymentStatus());

        response.setItems(
                invoiceItems.stream()
                        .map(this::mapInvoiceItem)
                        .toList()
        );

        response.setPayments(
                payments.stream()
                        .map(payment -> mapPaymentResponse(payment, invoice))
                        .toList()
        );

        response.setCreatedAt(invoice.getCreatedAt());

        return response;
    }

    private PaymentResponse mapPaymentResponse(
            PaymentEntity payment,
            InvoiceEntity invoice
    ) {

        PaymentResponse response = new PaymentResponse();

        response.setId(payment.getId());
        response.setInvoiceId(invoice.getId());
        response.setInvoiceNumber(invoice.getInvoiceNumber());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setReferenceNumber(payment.getReferenceNumber());
        response.setNotes(payment.getNotes());
        response.setPaidAt(payment.getPaidAt());
        response.setCreatedAt(payment.getCreatedAt());

        return response;
    }


    private record InvoiceContext(
            ShopEntity shop,
            ShopTaxProfileEntity taxProfile,
            boolean interState
    ) {
    }

    @Override
    @Transactional
    public PaymentResponse recordPayment(
            Long invoiceId,
            PaymentRequest request
    ) {
        Long shopId = currentUserService.getCurrentShopId();

        // 1. Retrieve and lock the invoice for this shop
        InvoiceEntity invoice = invoiceRepository
                .findByIdAndShopIdForUpdate(invoiceId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "INVOICE_NOT_FOUND",
                        "Invoice not found"
                ));

        // 2. Prevent payments against cancelled invoices
        if (invoice.getInvoiceStatus() == InvoiceStatus.CANCELLED) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVOICE_CANCELLED",
                    "Cannot record payment for a cancelled invoice"
            );
        }

        // 3. Validate the outstanding balance
        BigDecimal balanceDue = invoice.getBalanceDue();

        if (request.getAmount().compareTo(balanceDue) > 0) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "PAYMENT_EXCEEDS_BALANCE",
                    "Payment amount cannot exceed the outstanding balance"
            );
        }

        // 4. Create the payment transaction
        PaymentEntity payment = new PaymentEntity();

        payment.setInvoice(invoice);
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setReferenceNumber(request.getReferenceNumber());
        payment.setNotes(request.getNotes());
        payment.setPaidAt(Instant.now());

        payment = paymentRepository.saveAndFlush(payment);

        // 5. Update invoice payment totals
        BigDecimal amountPaid = zeroIfNull(invoice.getAmountPaid())
                .add(request.getAmount());

        BigDecimal remainingBalance = balanceDue
                .subtract(request.getAmount());

        invoice.setAmountPaid(amountPaid);
        invoice.setBalanceDue(remainingBalance);

        // 6. Update payment status
        if (remainingBalance.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setPaymentStatus(PaymentStatus.PAID);
        } else {
            invoice.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
        }

        invoiceRepository.save(invoice);

        // 7. Return the newly recorded payment
        return mapPaymentResponse(payment, invoice);
    }


}