package com.shopledger.product.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.product.dto.ProductTaxDetailRequest;
import com.shopledger.product.dto.ProductTaxDetailResponse;
import com.shopledger.product.entity.ProductEntity;
import com.shopledger.product.entity.ProductTaxDetailEntity;
import com.shopledger.product.repository.ProductRepository;
import com.shopledger.product.repository.ProductTaxDetailRepository;
import com.shopledger.product.service.impl.ProductTaxDetailServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductTaxDetailServiceImplTest {

    @Mock
    private ProductTaxDetailRepository productTaxDetailRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ProductTaxDetailServiceImpl productTaxDetailService;

    private ProductEntity product;

    @BeforeEach
    void setUp() {
        product = new ProductEntity();
        product.setId(100L);

        product.setActive(true);
    }

    @Test
    void shouldCreateProductTaxDetailsSuccessfully() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(product));

        when(productTaxDetailRepository
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        when(productTaxDetailRepository.save(any(ProductTaxDetailEntity.class)))
                .thenAnswer(invocation -> {
                    ProductTaxDetailEntity entity = invocation.getArgument(0);
                    entity.setId(500L);
                    return entity;
                });

        ProductTaxDetailRequest request = new ProductTaxDetailRequest(
                100L,
                "847130",
                new BigDecimal("18.00")
        );

        // Act
        ProductTaxDetailResponse response =
                productTaxDetailService.createTaxDetails(request);

        // Assert
        assertNotNull(response);
        assertEquals(500L, response.id());
        assertEquals(100L, response.productId());
        assertEquals("847130", response.hsnCode());
        assertEquals(new BigDecimal("18.00"), response.gstRate());

        // Verify
        verify(productRepository).findByIdAndShop_Id(100L, 1L);

        verify(productTaxDetailRepository)
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L);

        verify(productTaxDetailRepository)
                .save(any(ProductTaxDetailEntity.class));
    }

    @Test
    void shouldRejectCreationWhenTaxDetailsAlreadyExist() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(product));

        ProductTaxDetailEntity existingTaxDetails =
                new ProductTaxDetailEntity();

        existingTaxDetails.setProduct(product);
        existingTaxDetails.setHsnCode("847130");
        existingTaxDetails.setGstRate(new BigDecimal("18.00"));

        when(productTaxDetailRepository
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L))
                .thenReturn(Optional.of(existingTaxDetails));

        ProductTaxDetailRequest request = new ProductTaxDetailRequest(
                100L,
                "847130",
                new BigDecimal("18.00")
        );

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productTaxDetailService.createTaxDetails(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());

        assertEquals(
                "PRODUCT_TAX_DETAILS_ALREADY_EXISTS",
                exception.getErrorCode()
        );

        // Verify
        verify(productTaxDetailRepository, never())
                .save(any(ProductTaxDetailEntity.class));
    }

    @Test
    void shouldRejectCreationWhenProductDoesNotBelongToCurrentShop() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        ProductTaxDetailRequest request = new ProductTaxDetailRequest(
                100L,
                "847130",
                new BigDecimal("18.00")
        );

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productTaxDetailService.createTaxDetails(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "PRODUCT_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productTaxDetailRepository, never())
                .findByProduct_IdAndProduct_Shop_Id(anyLong(), anyLong());

        verify(productTaxDetailRepository, never())
                .save(any(ProductTaxDetailEntity.class));
    }

    @Test
    void shouldReturnProductTaxDetailsSuccessfully() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ProductTaxDetailEntity taxDetails =
                new ProductTaxDetailEntity();
        taxDetails.setId(500L);
        taxDetails.setProduct(product);
        taxDetails.setHsnCode("847130");
        taxDetails.setGstRate(new BigDecimal("18.00"));

        when(productTaxDetailRepository
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L))
                .thenReturn(Optional.of(taxDetails));

        // Act
        ProductTaxDetailResponse response =
                productTaxDetailService.getTaxDetails(100L);

        // Assert
        assertNotNull(response);
        assertEquals(500L, response.id());
        assertEquals(100L, response.productId());
        assertEquals("847130", response.hsnCode());
        assertEquals(new BigDecimal("18.00"), response.gstRate());

        // Verify
        verify(productTaxDetailRepository)
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L);
    }

    @Test
    void shouldThrowExceptionWhenProductTaxDetailsDoNotExist() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productTaxDetailRepository
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productTaxDetailService.getTaxDetails(100L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "PRODUCT_TAX_DETAILS_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productTaxDetailRepository)
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L);
    }

    @Test
    void shouldUpdateProductTaxDetailsSuccessfully() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(product));

        ProductTaxDetailEntity existingTaxDetails =
                new ProductTaxDetailEntity();

        existingTaxDetails.setId(500L);
        existingTaxDetails.setProduct(product);
        existingTaxDetails.setHsnCode("847130");
        existingTaxDetails.setGstRate(new BigDecimal("18.00"));

        when(productTaxDetailRepository
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L))
                .thenReturn(Optional.of(existingTaxDetails));

        when(productTaxDetailRepository.save(existingTaxDetails))
                .thenReturn(existingTaxDetails);

        ProductTaxDetailRequest request = new ProductTaxDetailRequest(
                100L,
                "847141",
                new BigDecimal("12.00")
        );

        // Act
        ProductTaxDetailResponse response =
                productTaxDetailService.updateTaxDetails(100L, request);

        // Assert
        assertNotNull(response);
        assertEquals(500L, response.id());
        assertEquals(100L, response.productId());
        assertEquals("847141", response.hsnCode());
        assertEquals(new BigDecimal("12.00"), response.gstRate());

        // Verify
        verify(productRepository).findByIdAndShop_Id(100L, 1L);

        verify(productTaxDetailRepository)
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L);

        verify(productTaxDetailRepository).save(existingTaxDetails);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingTaxDetails() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(product));

        when(productTaxDetailRepository
                .findByProduct_IdAndProduct_Shop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        ProductTaxDetailRequest request = new ProductTaxDetailRequest(
                100L,
                "847141",
                new BigDecimal("12.00")
        );

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productTaxDetailService.updateTaxDetails(100L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "PRODUCT_TAX_DETAILS_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productTaxDetailRepository, never())
                .save(any(ProductTaxDetailEntity.class));
    }

    @Test
    void shouldRejectUpdateWhenProductDoesNotBelongToCurrentShop() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(productRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        ProductTaxDetailRequest request = new ProductTaxDetailRequest(
                100L,
                "847141",
                new BigDecimal("12.00")
        );

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productTaxDetailService.updateTaxDetails(100L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        assertEquals(
                "PRODUCT_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(productTaxDetailRepository, never())
                .findByProduct_IdAndProduct_Shop_Id(anyLong(), anyLong());

        verify(productTaxDetailRepository, never())
                .save(any(ProductTaxDetailEntity.class));
    }

    @Test
    void shouldRejectUpdateWhenProductIdsDoNotMatch() {

        // Arrange
        ProductTaxDetailRequest request = new ProductTaxDetailRequest(
                101L,
                "847141",
                new BigDecimal("12.00")
        );

        // Act and Assert
        ApiException exception = assertThrows(
                ApiException.class,
                () -> productTaxDetailService.updateTaxDetails(100L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());

        assertEquals(
                "PRODUCT_ID_MISMATCH",
                exception.getErrorCode()
        );

        // Verify
        verifyNoInteractions(
                currentUserService,
                productRepository,
                productTaxDetailRepository
        );
    }


}
