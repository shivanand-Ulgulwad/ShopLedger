package com.shopledger.billing.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.billing.dto.*;
import com.shopledger.billing.entity.InvoiceEntity;
import com.shopledger.billing.entity.PaymentEntity;
import com.shopledger.billing.enums.InvoiceStatus;
import com.shopledger.billing.enums.PaymentMethod;
import com.shopledger.billing.enums.PaymentStatus;
import com.shopledger.billing.repository.InvoiceItemRepository;
import com.shopledger.billing.repository.InvoiceRepository;
import com.shopledger.billing.repository.PaymentRepository;
import com.shopledger.billing.service.impl.BillingServiceImpl;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceImplTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private InvoiceItemRepository invoiceItemRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductTaxDetailRepository productTaxDetailRepository;

    @Mock
    private ShopTaxProfileRepository shopTaxProfileRepository;

    @Mock
    private ShopRepository shopRepository;

    @Mock
    private InventoryService inventoryService;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private BillingServiceImpl billingService;

    @BeforeEach
    void setUp() {
        // Test setup will be added here.
    }

    @Test
    void createInvoice_shouldCreateIntraStateInvoiceSuccessfully() {

        // Arrange
        Long shopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setName("Keyboard");
        product.setSku("KEY-001");
        product.setSellingPrice(new BigDecimal("1180.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();
        taxDetail.setProduct(product);
        taxDetail.setGstRate(new BigDecimal("18.00"));
        taxDetail.setHsnCode("847160");

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));
        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(productId, shopId))
                .thenReturn(Optional.of(taxDetail));

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> {
                    InvoiceEntity invoice = invocation.getArgument(0);
                    invoice.setId(500L);
                    return invoice;
                });

        when(invoiceItemRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        InvoiceResponse response = billingService.createInvoice(request);

        // Assert
        assertNotNull(response);
        assertEquals(500L, response.getId());
        assertEquals(new BigDecimal("1180.00"), response.getGrandTotal());
        assertEquals(new BigDecimal("1000.00"), response.getItems().get(0).getTaxableAmount());
        assertEquals(new BigDecimal("90.00"), response.getCgstAmount());
        assertEquals(new BigDecimal("90.00"), response.getSgstAmount());
        assertEquals(BigDecimal.ZERO, response.getIgstAmount());
        assertEquals(PaymentStatus.UNPAID, response.getPaymentStatus());

        verify(inventoryService).stockOut(any(StockMovementRequest.class));
        verify(invoiceRepository).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository).saveAll(anyList());
    }

    @Test
    void createInvoice_shouldCalculateIgstForInterStateSupply() {

        // Arrange
        Long shopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setName("Keyboard");
        product.setSku("KEY-001");
        product.setSellingPrice(new BigDecimal("1180.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();
        taxDetail.setProduct(product);
        taxDetail.setGstRate(new BigDecimal("18.00"));
        taxDetail.setHsnCode("847160");

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("29");
        request.setItems(List.of(itemRequest));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));
        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(productId, shopId))
                .thenReturn(Optional.of(taxDetail));

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> {
                    InvoiceEntity invoice = invocation.getArgument(0);
                    invoice.setId(501L);
                    return invoice;
                });

        when(invoiceItemRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        InvoiceResponse response = billingService.createInvoice(request);

        // Assert
        assertNotNull(response);
        assertEquals(501L, response.getId());
        assertEquals(new BigDecimal("1180.00"), response.getGrandTotal());
        assertEquals(new BigDecimal("1000.00"), response.getItems().get(0).getTaxableAmount());
        assertEquals(new BigDecimal("180.00"), response.getIgstAmount());
        assertEquals(0, new BigDecimal("0.00").compareTo(response.getCgstAmount()));
        assertEquals(0, new BigDecimal("0.00").compareTo(response.getSgstAmount()));

        verify(inventoryService).stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldCalculateGstAfterApplyingDiscount() {

        // Arrange
        Long shopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setName("Keyboard");
        product.setSku("KEY-001");
        product.setSellingPrice(new BigDecimal("1180.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();
        taxDetail.setProduct(product);
        taxDetail.setGstRate(new BigDecimal("18.00"));
        taxDetail.setHsnCode("847160");

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(new BigDecimal("118.00"));

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));
        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(productId, shopId))
                .thenReturn(Optional.of(taxDetail));

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> {
                    InvoiceEntity invoice = invocation.getArgument(0);
                    invoice.setId(502L);
                    return invoice;
                });

        when(invoiceItemRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        InvoiceResponse response = billingService.createInvoice(request);

        // Assert
        assertNotNull(response);
        assertEquals(502L, response.getId());

        assertEquals(0, new BigDecimal("1180.00")
                .compareTo(response.getSubtotal()));

        assertEquals(0, new BigDecimal("118.00")
                .compareTo(response.getDiscountAmount()));

        assertEquals(0, new BigDecimal("900.00")
                .compareTo(response.getItems().get(0).getTaxableAmount()));

        assertEquals(0, new BigDecimal("81.00")
                .compareTo(response.getCgstAmount()));

        assertEquals(0, new BigDecimal("81.00")
                .compareTo(response.getSgstAmount()));

        assertEquals(0, new BigDecimal("1062.00")
                .compareTo(response.getGrandTotal()));

        verify(inventoryService).stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldRejectProductFromAnotherShop() {

        // Arrange
        Long currentShopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(currentShopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        when(currentUserService.getCurrentShopId()).thenReturn(currentShopId);
        when(shopRepository.findById(currentShopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(currentShopId))
                .thenReturn(Optional.of(taxProfile));

        // Product does not belong to the current shop.
        when(productRepository.findByIdAndShop_Id(productId, currentShopId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("PRODUCT_NOT_FOUND", exception.getErrorCode());

        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never()).stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldRejectInactiveProduct() {

        // Arrange
        Long shopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setName("Keyboard");
        product.setSku("KEY-001");
        product.setSellingPrice(new BigDecimal("1180.00"));
        product.setStockQuantity(10);
        product.setActive(false);

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("PRODUCT_INACTIVE", exception.getErrorCode());

        verify(productTaxDetailRepository, never())
                .findByProduct_IdAndProduct_Shop_Id(productId, shopId);

        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never()).stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldRejectProductWithoutTaxDetails() {

        // Arrange
        Long shopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setName("Keyboard");
        product.setSku("KEY-001");
        product.setSellingPrice(new BigDecimal("1180.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));

        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(productId, shopId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("PRODUCT_TAX_DETAILS_NOT_FOUND", exception.getErrorCode());

        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never()).stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldRejectFutureInvoiceDate() {

        // Arrange
        Long shopId = 1L;

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now().plusDays(1));
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of());

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("INVALID_INVOICE_DATE", exception.getErrorCode());

        verify(shopRepository, never()).findById(anyLong());
        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never()).stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldPropagateExceptionWhenStockDeductionFails() {

        // Arrange
        Long shopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setName("Keyboard");
        product.setSku("KEY-001");
        product.setSellingPrice(new BigDecimal("1180.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();
        taxDetail.setProduct(product);
        taxDetail.setGstRate(new BigDecimal("18.00"));
        taxDetail.setHsnCode("847160");

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));
        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(productId, shopId))
                .thenReturn(Optional.of(taxDetail));

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> {
                    InvoiceEntity invoice = invocation.getArgument(0);
                    invoice.setId(503L);
                    return invoice;
                });

        doThrow(new ApiException(
                HttpStatus.BAD_REQUEST,
                "INSUFFICIENT_STOCK",
                "Insufficient stock"
        )).when(inventoryService).stockOut(any(StockMovementRequest.class));

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("INSUFFICIENT_STOCK", exception.getErrorCode());

        verify(invoiceRepository).save(any(InvoiceEntity.class));
        verify(inventoryService).stockOut(any(StockMovementRequest.class));

        verify(invoiceItemRepository, never()).saveAll(anyList());
    }

    @Test
    void createInvoice_shouldRejectNegativeDiscount() {
        Long shopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setName("Keyboard");
        product.setSku("KEY-001");
        product.setSellingPrice(new BigDecimal("1180.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();
        taxDetail.setProduct(product);
        taxDetail.setHsnCode("847160");
        taxDetail.setGstRate(new BigDecimal("18.00"));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));
        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(productId, shopId))
                .thenReturn(Optional.of(taxDetail));

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(new BigDecimal("-100.00"));

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("INVALID_DISCOUNT", exception.getErrorCode());

        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never()).stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldRejectUnregisteredShop() {
        Long shopId = 1L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(false);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(100L);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("SHOP_NOT_REGISTERED", exception.getErrorCode());

        verify(productRepository, never())
                .findByIdAndShop_Id(any(), any());

        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never())
                .stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldRejectWhenShopTaxProfileIsMissing() {
        Long shopId = 1L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.empty());

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(100L);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals(
                "SHOP_TAX_PROFILE_NOT_FOUND",
                exception.getErrorCode()
        );

        verify(productRepository, never())
                .findByIdAndShop_Id(any(), any());

        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never())
                .stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldCreateInvoiceWithMultipleProductsSuccessfully() {
        Long shopId = 1L;
        Long keyboardId = 100L;
        Long mouseId = 101L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity keyboard = new ProductEntity();
        keyboard.setId(keyboardId);
        keyboard.setShop(shop);
        keyboard.setName("Keyboard");
        keyboard.setSku("KEY-001");
        keyboard.setSellingPrice(new BigDecimal("1180.00"));
        keyboard.setStockQuantity(10);
        keyboard.setActive(true);

        ProductEntity mouse = new ProductEntity();
        mouse.setId(mouseId);
        mouse.setShop(shop);
        mouse.setName("Mouse");
        mouse.setSku("MOU-001");
        mouse.setSellingPrice(new BigDecimal("590.00"));
        mouse.setStockQuantity(20);
        mouse.setActive(true);

        ProductTaxDetailEntity keyboardTax = new ProductTaxDetailEntity();
        keyboardTax.setProduct(keyboard);
        keyboardTax.setHsnCode("847160");
        keyboardTax.setGstRate(new BigDecimal("18.00"));

        ProductTaxDetailEntity mouseTax = new ProductTaxDetailEntity();
        mouseTax.setProduct(mouse);
        mouseTax.setHsnCode("847160");
        mouseTax.setGstRate(new BigDecimal("18.00"));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));

        when(productRepository.findByIdAndShop_Id(keyboardId, shopId))
                .thenReturn(Optional.of(keyboard));
        when(productRepository.findByIdAndShop_Id(mouseId, shopId))
                .thenReturn(Optional.of(mouse));

        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(keyboardId, shopId))
                .thenReturn(Optional.of(keyboardTax));
        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(mouseId, shopId))
                .thenReturn(Optional.of(mouseTax));

        InvoiceItemRequest keyboardRequest = new InvoiceItemRequest();
        keyboardRequest.setProductId(keyboardId);
        keyboardRequest.setQuantity(1);
        keyboardRequest.setDiscountAmount(new BigDecimal("100.00"));

        InvoiceItemRequest mouseRequest = new InvoiceItemRequest();
        mouseRequest.setProductId(mouseId);
        mouseRequest.setQuantity(2);
        mouseRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(keyboardRequest, mouseRequest));

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(invoiceItemRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InvoiceResponse response = billingService.createInvoice(request);

        assertNotNull(response);
        assertEquals(2, response.getItems().size());

        assertEquals(0, new BigDecimal("2360.00").compareTo(response.getSubtotal()));
        assertEquals(0, new BigDecimal("100.00").compareTo(response.getDiscountAmount()));
        assertEquals(0, new BigDecimal("172.38").compareTo(response.getCgstAmount()));
        assertEquals(0, new BigDecimal("172.37").compareTo(response.getSgstAmount()));
        assertEquals(0, new BigDecimal("344.75").compareTo(response.getTotalTax()));
        assertEquals(0, new BigDecimal("2260.00").compareTo(response.getGrandTotal()));

        verify(inventoryService, times(1))
                .stockOut(argThat(movement ->
                        movement.getProductId().equals(keyboardId)
                                && movement.getQuantity().equals(1)));

        verify(inventoryService, times(1))
                .stockOut(argThat(movement ->
                        movement.getProductId().equals(mouseId)
                                && movement.getQuantity().equals(2)));

        verify(invoiceRepository, times(1)).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, times(1)).saveAll(anyList());
    }

    @Test
    void createInvoice_shouldCreateInvoiceSuccessfullyWithZeroDiscount() {
        Long shopId = 1L;
        Long productId = 100L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        ProductEntity product = new ProductEntity();
        product.setId(productId);
        product.setShop(shop);
        product.setName("Keyboard");
        product.setSku("KEY-001");
        product.setSellingPrice(new BigDecimal("1180.00"));
        product.setStockQuantity(10);
        product.setActive(true);

        ProductTaxDetailEntity taxDetail = new ProductTaxDetailEntity();
        taxDetail.setProduct(product);
        taxDetail.setHsnCode("847160");
        taxDetail.setGstRate(new BigDecimal("18.00"));

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.of(product));
        when(productTaxDetailRepository.findByProduct_IdAndProduct_Shop_Id(productId, shopId))
                .thenReturn(Optional.of(taxDetail));

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(invoiceItemRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        InvoiceResponse response = billingService.createInvoice(request);

        assertNotNull(response);
        assertEquals(1, response.getItems().size());

        assertEquals(0, new BigDecimal("1180.00").compareTo(response.getSubtotal()));
        assertEquals(0, BigDecimal.ZERO.compareTo(response.getDiscountAmount()));
        assertEquals(0, new BigDecimal("90.00").compareTo(response.getCgstAmount()));
        assertEquals(0, new BigDecimal("90.00").compareTo(response.getSgstAmount()));
        assertEquals(0, new BigDecimal("180.00").compareTo(response.getTotalTax()));
        assertEquals(0, new BigDecimal("1180.00").compareTo(response.getGrandTotal()));

        verify(inventoryService, times(1))
                .stockOut(any(StockMovementRequest.class));

        verify(invoiceRepository, times(1))
                .save(any(InvoiceEntity.class));
    }

    @Test
    void createInvoice_shouldRejectWhenProductDoesNotExist() {
        Long shopId = 1L;
        Long productId = 999L;

        ShopEntity shop = new ShopEntity();
        shop.setId(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setStateCode("27");
        taxProfile.setRegistered(true);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId)).thenReturn(Optional.of(shop));
        when(shopTaxProfileRepository.findByShop_Id(shopId))
                .thenReturn(Optional.of(taxProfile));
        when(productRepository.findByIdAndShop_Id(productId, shopId))
                .thenReturn(Optional.empty());

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(productId);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("PRODUCT_NOT_FOUND", exception.getErrorCode());

        verify(productTaxDetailRepository, never())
                .findByProduct_IdAndProduct_Shop_Id(any(), any());
        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never())
                .stockOut(any(StockMovementRequest.class));
    }

    @Test
    void createInvoice_shouldRejectWhenShopDoesNotExist() {
        Long shopId = 1L;

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);
        when(shopRepository.findById(shopId))
                .thenReturn(Optional.empty());

        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setProductId(100L);
        itemRequest.setQuantity(1);
        itemRequest.setDiscountAmount(BigDecimal.ZERO);

        InvoiceRequest request = new InvoiceRequest();
        request.setInvoiceDate(LocalDate.now());
        request.setPlaceOfSupplyStateCode("27");
        request.setItems(List.of(itemRequest));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.createInvoice(request)
        );

        assertEquals("SHOP_NOT_FOUND", exception.getErrorCode());

        verify(shopTaxProfileRepository, never())
                .findByShop_Id(any());

        verify(productRepository, never())
                .findByIdAndShop_Id(any(), any());

        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
        verify(invoiceItemRepository, never()).saveAll(anyList());
        verify(inventoryService, never())
                .stockOut(any(StockMovementRequest.class));
    }

    @Test
    void getInvoice_shouldReturnInvoiceSuccessfully() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 500L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceNumber("INV-2026-001");
        invoice.setInvoiceDate(LocalDate.now());

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(invoiceRepository.findByIdAndShop_Id(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        when(invoiceItemRepository
                .findAllByInvoice_IdAndInvoice_Shop_Id(invoiceId, shopId))
                .thenReturn(List.of());

        when(paymentRepository
                .findAllByInvoice_IdAndInvoice_Shop_IdOrderByPaidAtAsc(invoiceId, shopId))
                .thenReturn(List.of());

        // Act
        InvoiceResponse response = billingService.getInvoice(invoiceId);

        // Assert
        assertNotNull(response);
        assertEquals(invoiceId, response.getId());
        assertEquals("INV-2026-001", response.getInvoiceNumber());
        assertEquals(LocalDate.now(), response.getInvoiceDate());

        assertNotNull(response.getItems());
        assertTrue(response.getItems().isEmpty());

        assertNotNull(response.getPayments());
        assertTrue(response.getPayments().isEmpty());

        verify(currentUserService).getCurrentShopId();
        verify(invoiceRepository).findByIdAndShop_Id(invoiceId, shopId);
        verify(invoiceItemRepository)
                .findAllByInvoice_IdAndInvoice_Shop_Id(invoiceId, shopId);
        verify(paymentRepository)
                .findAllByInvoice_IdAndInvoice_Shop_IdOrderByPaidAtAsc(invoiceId, shopId);
    }

    @Test
    void getInvoice_shouldReturnPaymentHistory() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 500L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceNumber("INV-2026-002");

        PaymentEntity firstPayment = new PaymentEntity();
        firstPayment.setId(1L);
        firstPayment.setAmount(new BigDecimal("500.00"));
        firstPayment.setPaymentMethod(PaymentMethod.UPI);
        firstPayment.setReferenceNumber("UPI-REF-001");
        firstPayment.setNotes("First payment");
        firstPayment.setPaidAt(Instant.parse("2026-12-30T10:00:00Z"));
        firstPayment.setCreatedAt(Instant.parse("2026-12-30T10:01:00Z"));

        PaymentEntity secondPayment = new PaymentEntity();
        secondPayment.setId(2L);
        secondPayment.setAmount(new BigDecimal("300.00"));
        secondPayment.setPaymentMethod(PaymentMethod.CASH);
        secondPayment.setReferenceNumber("CASH-REF-001");
        secondPayment.setNotes("Second payment");
        secondPayment.setPaidAt(Instant.parse("2026-12-31T10:00:00Z"));
        secondPayment.setCreatedAt(Instant.parse("2026-12-31T10:01:00Z"));

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(invoiceRepository.findByIdAndShop_Id(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        when(invoiceItemRepository
                .findAllByInvoice_IdAndInvoice_Shop_Id(invoiceId, shopId))
                .thenReturn(List.of());

        when(paymentRepository
                .findAllByInvoice_IdAndInvoice_Shop_IdOrderByPaidAtAsc(invoiceId, shopId))
                .thenReturn(List.of(firstPayment, secondPayment));

        // Act
        InvoiceResponse response = billingService.getInvoice(invoiceId);

        // Assert
        assertNotNull(response);
        assertEquals(2, response.getPayments().size());

        assertEquals(1L, response.getPayments().get(0).getId());
        assertEquals(invoiceId, response.getPayments().get(0).getInvoiceId());
        assertEquals("INV-2026-002", response.getPayments().get(0).getInvoiceNumber());
        assertEquals(0, new BigDecimal("500.00")
                .compareTo(response.getPayments().get(0).getAmount()));
        assertEquals(PaymentMethod.UPI, response.getPayments().get(0).getPaymentMethod());
        assertEquals("UPI-REF-001", response.getPayments().get(0).getReferenceNumber());

        assertEquals(2L, response.getPayments().get(1).getId());
        assertEquals(0, new BigDecimal("300.00")
                .compareTo(response.getPayments().get(1).getAmount()));
        assertEquals(PaymentMethod.CASH, response.getPayments().get(1).getPaymentMethod());

        assertEquals(
                Instant.parse("2026-12-30T10:00:00Z"),
                response.getPayments().get(0).getPaidAt()
        );

        assertEquals(
                Instant.parse("2026-12-31T10:00:00Z"),
                response.getPayments().get(1).getPaidAt()
        );

        verify(paymentRepository)
                .findAllByInvoice_IdAndInvoice_Shop_IdOrderByPaidAtAsc(invoiceId, shopId);
    }

    @Test
    void getInvoice_shouldRejectInvoiceFromAnotherShop() {

        // Arrange
        Long currentShopId = 1L;
        Long invoiceId = 500L;

        when(currentUserService.getCurrentShopId())
                .thenReturn(currentShopId);

        // Invoice does not belong to the authenticated shop.
        when(invoiceRepository.findByIdAndShop_Id(invoiceId, currentShopId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.getInvoice(invoiceId)
        );

        assertEquals("INVOICE_NOT_FOUND", exception.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        // Child records must never be queried.
        verify(invoiceItemRepository, never())
                .findAllByInvoice_IdAndInvoice_Shop_Id(any(), any());

        verify(paymentRepository, never())
                .findAllByInvoice_IdAndInvoice_Shop_IdOrderByPaidAtAsc(any(), any());
    }

    @Test
    void recordPayment_shouldRecordPartialPaymentSuccessfully() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 500L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceNumber("INV-2026-001");
        invoice.setInvoiceStatus(InvoiceStatus.COMPLETED);
        invoice.setPaymentStatus(PaymentStatus.UNPAID);
        invoice.setGrandTotal(new BigDecimal("1180.00"));
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setBalanceDue(new BigDecimal("1180.00"));

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setPaymentMethod(PaymentMethod.UPI);
        request.setReferenceNumber("UPI-REF-001");
        request.setNotes("Partial payment");

        when(currentUserService.getCurrentShopId())
                .thenReturn(shopId);

        when(invoiceRepository.findByIdAndShopIdForUpdate(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        when(paymentRepository.saveAndFlush(any(PaymentEntity.class)))
                .thenAnswer(invocation -> {
                    PaymentEntity payment = invocation.getArgument(0);
                    payment.setId(1L);
                    return payment;
                });

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentResponse response = billingService.recordPayment(invoiceId, request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(invoiceId, response.getInvoiceId());
        assertEquals("INV-2026-001", response.getInvoiceNumber());

        assertEquals(0, new BigDecimal("500.00").compareTo(response.getAmount()));
        assertEquals(PaymentMethod.UPI, response.getPaymentMethod());
        assertEquals("UPI-REF-001", response.getReferenceNumber());

        assertEquals(0, new BigDecimal("500.00")
                .compareTo(invoice.getAmountPaid()));

        assertEquals(0, new BigDecimal("680.00")
                .compareTo(invoice.getBalanceDue()));

        assertEquals(PaymentStatus.PARTIALLY_PAID, invoice.getPaymentStatus());

        verify(invoiceRepository).findByIdAndShopIdForUpdate(invoiceId, shopId);
        verify(paymentRepository).saveAndFlush(any(PaymentEntity.class));
        verify(invoiceRepository).save(invoice);
    }

    @Test
    void recordPayment_shouldMarkInvoiceAsPaidWhenFullBalanceIsReceived() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 501L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceNumber("INV-2026-002");
        invoice.setInvoiceStatus(InvoiceStatus.COMPLETED);
        invoice.setPaymentStatus(PaymentStatus.UNPAID);
        invoice.setGrandTotal(new BigDecimal("1180.00"));
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setBalanceDue(new BigDecimal("1180.00"));

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("1180.00"));
        request.setPaymentMethod(PaymentMethod.CASH);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(invoiceRepository.findByIdAndShopIdForUpdate(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        when(paymentRepository.saveAndFlush(any(PaymentEntity.class)))
                .thenAnswer(invocation -> {
                    PaymentEntity payment = invocation.getArgument(0);
                    payment.setId(2L);
                    return payment;
                });

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentResponse response = billingService.recordPayment(invoiceId, request);

        // Assert
        assertNotNull(response);
        assertEquals(2L, response.getId());
        assertEquals(PaymentMethod.CASH, response.getPaymentMethod());

        assertEquals(0, new BigDecimal("1180.00")
                .compareTo(invoice.getAmountPaid()));

        assertEquals(0, BigDecimal.ZERO.compareTo(invoice.getBalanceDue()));

        assertEquals(PaymentStatus.PAID, invoice.getPaymentStatus());

        verify(paymentRepository).saveAndFlush(any(PaymentEntity.class));
        verify(invoiceRepository).save(invoice);
    }

    @Test
    void recordPayment_shouldRejectPaymentExceedingBalance() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 502L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceStatus(InvoiceStatus.COMPLETED);
        invoice.setBalanceDue(new BigDecimal("680.00"));
        invoice.setAmountPaid(new BigDecimal("500.00"));

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("700.00"));
        request.setPaymentMethod(PaymentMethod.UPI);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(invoiceRepository.findByIdAndShopIdForUpdate(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.recordPayment(invoiceId, request)
        );

        assertEquals("PAYMENT_EXCEEDS_BALANCE", exception.getErrorCode());
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());

        verify(paymentRepository, never()).saveAndFlush(any(PaymentEntity.class));
        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
    }

    @Test
    void recordPayment_shouldRejectPaymentForCancelledInvoice() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 503L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceStatus(InvoiceStatus.CANCELLED);
        invoice.setBalanceDue(new BigDecimal("1180.00"));
        invoice.setAmountPaid(BigDecimal.ZERO);

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setPaymentMethod(PaymentMethod.UPI);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(invoiceRepository.findByIdAndShopIdForUpdate(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.recordPayment(invoiceId, request)
        );

        assertEquals("INVOICE_CANCELLED", exception.getErrorCode());
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());

        verify(paymentRepository, never()).saveAndFlush(any(PaymentEntity.class));
        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
    }

    @Test
    void recordPayment_shouldRejectInvoiceNotFoundForCurrentShop() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 504L;

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setPaymentMethod(PaymentMethod.CASH);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(invoiceRepository.findByIdAndShopIdForUpdate(invoiceId, shopId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> billingService.recordPayment(invoiceId, request)
        );

        assertEquals("INVOICE_NOT_FOUND", exception.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        verify(paymentRepository, never()).saveAndFlush(any(PaymentEntity.class));
        verify(invoiceRepository, never()).save(any(InvoiceEntity.class));
    }

    @Test
    void recordPayment_shouldMarkInvoicePaidAfterMultiplePayments() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 505L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceNumber("INV-2026-005");
        invoice.setInvoiceStatus(InvoiceStatus.COMPLETED);
        invoice.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
        invoice.setGrandTotal(new BigDecimal("1180.00"));
        invoice.setAmountPaid(new BigDecimal("500.00"));
        invoice.setBalanceDue(new BigDecimal("680.00"));

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("680.00"));
        request.setPaymentMethod(PaymentMethod.CASH);

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(invoiceRepository.findByIdAndShopIdForUpdate(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        when(paymentRepository.saveAndFlush(any(PaymentEntity.class)))
                .thenAnswer(invocation -> {
                    PaymentEntity payment = invocation.getArgument(0);
                    payment.setId(3L);
                    return payment;
                });

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentResponse response = billingService.recordPayment(invoiceId, request);

        // Assert
        assertNotNull(response);

        assertEquals(0, new BigDecimal("680.00")
                .compareTo(response.getAmount()));

        assertEquals(0, new BigDecimal("1180.00")
                .compareTo(invoice.getAmountPaid()));

        assertEquals(0, BigDecimal.ZERO.compareTo(invoice.getBalanceDue()));

        assertEquals(PaymentStatus.PAID, invoice.getPaymentStatus());

        verify(paymentRepository).saveAndFlush(any(PaymentEntity.class));
        verify(invoiceRepository).save(invoice);
    }

    @Test
    void recordPayment_shouldSavePaymentWithCorrectDetails() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 506L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceNumber("INV-2026-006");
        invoice.setInvoiceStatus(InvoiceStatus.COMPLETED);
        invoice.setPaymentStatus(PaymentStatus.UNPAID);
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setBalanceDue(new BigDecimal("1180.00"));

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("300.00"));
        request.setPaymentMethod(PaymentMethod.UPI);
        request.setReferenceNumber("UPI-TEST-006");
        request.setNotes("Customer advance payment");

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(invoiceRepository.findByIdAndShopIdForUpdate(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        when(paymentRepository.saveAndFlush(any(PaymentEntity.class)))
                .thenAnswer(invocation -> {
                    PaymentEntity payment = invocation.getArgument(0);
                    payment.setId(4L);
                    return payment;
                });

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        billingService.recordPayment(invoiceId, request);

        // Assert
        ArgumentCaptor<PaymentEntity> captor =
                ArgumentCaptor.forClass(PaymentEntity.class);

        verify(paymentRepository).saveAndFlush(captor.capture());

        PaymentEntity savedPayment = captor.getValue();

        assertSame(invoice, savedPayment.getInvoice());

        assertEquals(0, new BigDecimal("300.00")
                .compareTo(savedPayment.getAmount()));

        assertEquals(PaymentMethod.UPI, savedPayment.getPaymentMethod());
        assertEquals("UPI-TEST-006", savedPayment.getReferenceNumber());
        assertEquals("Customer advance payment", savedPayment.getNotes());

        assertNotNull(savedPayment.getPaidAt());
    }

    @Test
    void recordPayment_shouldReturnCorrectPaymentResponse() {

        // Arrange
        Long shopId = 1L;
        Long invoiceId = 507L;

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(invoiceId);
        invoice.setInvoiceNumber("INV-2026-007");
        invoice.setInvoiceStatus(InvoiceStatus.COMPLETED);
        invoice.setPaymentStatus(PaymentStatus.UNPAID);
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setBalanceDue(new BigDecimal("1180.00"));

        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("250.00"));
        request.setPaymentMethod(PaymentMethod.CARD);
        request.setReferenceNumber("CARD-REF-007");
        request.setNotes("Card payment");

        when(currentUserService.getCurrentShopId()).thenReturn(shopId);

        when(invoiceRepository.findByIdAndShopIdForUpdate(invoiceId, shopId))
                .thenReturn(Optional.of(invoice));

        when(paymentRepository.saveAndFlush(any(PaymentEntity.class)))
                .thenAnswer(invocation -> {
                    PaymentEntity payment = invocation.getArgument(0);
                    payment.setId(5L);
                    return payment;
                });

        when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentResponse response = billingService.recordPayment(invoiceId, request);

        // Assert
        assertNotNull(response);
        assertEquals(5L, response.getId());
        assertEquals(invoiceId, response.getInvoiceId());
        assertEquals("INV-2026-007", response.getInvoiceNumber());

        assertEquals(0, new BigDecimal("250.00")
                .compareTo(response.getAmount()));

        assertEquals(PaymentMethod.CARD, response.getPaymentMethod());
        assertEquals("CARD-REF-007", response.getReferenceNumber());
        assertEquals("Card payment", response.getNotes());
        assertNotNull(response.getPaidAt());
    }

}