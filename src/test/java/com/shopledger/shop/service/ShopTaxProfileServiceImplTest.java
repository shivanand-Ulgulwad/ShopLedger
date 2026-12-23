
package com.shopledger.shop.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.shop.dto.ShopTaxProfileRequest;
import com.shopledger.shop.dto.ShopTaxProfileResponse;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.entity.ShopTaxProfileEntity;
import com.shopledger.shop.repository.ShopRepository;
import com.shopledger.shop.repository.ShopTaxProfileRepository;
import com.shopledger.shop.service.impl.ShopTaxProfileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShopTaxProfileServiceImplTest {

    @Mock
    private ShopTaxProfileRepository shopTaxProfileRepository;

    @Mock
    private ShopRepository shopRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ShopTaxProfileServiceImpl shopTaxProfileService;

    private ShopEntity shop;

    @BeforeEach
    void setUp() {
        shop = new ShopEntity();
        shop.setId(1L);
    }

    @Test
    void shouldCreateTaxProfileSuccessfully() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.empty());

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        when(shopTaxProfileRepository.save(any(ShopTaxProfileEntity.class)))
                .thenAnswer(invocation -> {
                    ShopTaxProfileEntity entity = invocation.getArgument(0);
                    entity.setId(500L);
                    return entity;
                });

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");
        request.setRegistered(true);

        // Act
        ShopTaxProfileResponse response =
                shopTaxProfileService.createTaxProfile(request);

        // Assert
        assertNotNull(response);
        assertEquals(500L, response.id());
        assertEquals("27ABCDE1234F1Z5", response.gstin());
        assertEquals("27", response.stateCode());
        assertEquals("Maharashtra", response.stateName());
        assertTrue(response.registered());

        // Verify
        verify(currentUserService).getCurrentShopId();
        verify(shopTaxProfileRepository).findByShop_Id(1L);
        verify(shopRepository).findById(1L);
        verify(shopTaxProfileRepository).save(any(ShopTaxProfileEntity.class));
    }

    @Test
    void shouldRejectCreationWhenTaxProfileAlreadyExists() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.of(new ShopTaxProfileEntity()));

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");
        request.setRegistered(true);

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> shopTaxProfileService.createTaxProfile(request)
        );

        // Assert
        assertEquals("SHOP_TAX_PROFILE_ALREADY_EXISTS",
                exception.getErrorCode());

        // Verify
        verify(shopTaxProfileRepository).findByShop_Id(1L);
        verify(shopRepository, never()).findById(anyLong());
        verify(shopTaxProfileRepository, never()).save(any());
    }

    @Test
    void shouldRejectCreationWhenShopDoesNotExist() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.empty());

        when(shopRepository.findById(1L))
                .thenReturn(Optional.empty());

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");
        request.setRegistered(true);

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> shopTaxProfileService.createTaxProfile(request)
        );

        // Assert
        assertEquals("SHOP_NOT_FOUND", exception.getErrorCode());

        // Verify
        verify(shopRepository).findById(1L);
        verify(shopTaxProfileRepository, never()).save(any());
    }

    @Test
    void shouldGetTaxProfileSuccessfully() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setId(500L);
        taxProfile.setGstin("27ABCDE1234F1Z5");
        taxProfile.setStateCode("27");
        taxProfile.setStateName("Maharashtra");
        taxProfile.setRegistered(true);

        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.of(taxProfile));

        // Act
        ShopTaxProfileResponse response =
                shopTaxProfileService.getTaxProfile();

        // Assert
        assertNotNull(response);
        assertEquals(500L, response.id());
        assertEquals("27ABCDE1234F1Z5", response.gstin());
        assertEquals("27", response.stateCode());
        assertEquals("Maharashtra", response.stateName());
        assertTrue(response.registered());

        // Verify
        verify(currentUserService).getCurrentShopId();
        verify(shopTaxProfileRepository).findByShop_Id(1L);
        verify(shopTaxProfileRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenTaxProfileDoesNotExist() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> shopTaxProfileService.getTaxProfile()
        );

        // Assert
        assertEquals(
                "SHOP_TAX_PROFILE_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(currentUserService).getCurrentShopId();
        verify(shopTaxProfileRepository).findByShop_Id(1L);
        verify(shopTaxProfileRepository, never()).save(any());
    }

    @Test
    void shouldUpdateTaxProfileSuccessfully() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        ShopTaxProfileEntity existing = new ShopTaxProfileEntity();
        existing.setId(500L);
        existing.setGstin("27ABCDE1234F1Z5");
        existing.setStateCode("27");
        existing.setStateName("Maharashtra");
        existing.setRegistered(true);

        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.of(existing));

        when(shopTaxProfileRepository.save(any(ShopTaxProfileEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("29ABCDE1234F1Z5");
        request.setStateCode("29");
        request.setStateName("Karnataka");
        request.setRegistered(true);

        // Act
        ShopTaxProfileResponse response =
                shopTaxProfileService.updateTaxProfile(request);

        // Assert
        assertNotNull(response);
        assertEquals(500L, response.id());
        assertEquals("29ABCDE1234F1Z5", response.gstin());
        assertEquals("29", response.stateCode());
        assertEquals("Karnataka", response.stateName());
        assertTrue(response.registered());

        // Verify
        verify(currentUserService).getCurrentShopId();
        verify(shopTaxProfileRepository).findByShop_Id(1L);
        verify(shopTaxProfileRepository).save(existing);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingTaxProfile() {

        // Arrange
        when(currentUserService.getCurrentShopId())
                .thenReturn(1L);

        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.empty());

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("29ABCDE1234F1Z5");
        request.setStateCode("29");
        request.setStateName("Karnataka");
        request.setRegistered(true);

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> shopTaxProfileService.updateTaxProfile(request)
        );

        // Assert
        assertEquals(
                "SHOP_TAX_PROFILE_NOT_FOUND",
                exception.getErrorCode()
        );

        // Verify
        verify(currentUserService).getCurrentShopId();
        verify(shopTaxProfileRepository).findByShop_Id(1L);
        verify(shopTaxProfileRepository, never()).save(any());
    }

    @Test
    void shouldNormalizeGstinWhenCreatingTaxProfile() {

        // Arrange
        when(currentUserService.getCurrentShopId()).thenReturn(1L);
        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.empty());
        when(shopRepository.findById(1L)).thenReturn(Optional.of(shop));

        when(shopTaxProfileRepository.save(any(ShopTaxProfileEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("  27abcde1234f1z5  ");
        request.setStateCode("27");
        request.setStateName("Maharashtra");
        request.setRegistered(true);

        // Act
        ShopTaxProfileResponse response =
                shopTaxProfileService.createTaxProfile(request);

        // Assert
        assertEquals("27ABCDE1234F1Z5", response.gstin());
    }

    @Test
    void shouldCreateTaxProfileWithoutGstinWhenShopIsNotRegistered() {

        // Arrange
        when(currentUserService.getCurrentShopId()).thenReturn(1L);
        when(shopTaxProfileRepository.findByShop_Id(1L))
                .thenReturn(Optional.empty());
        when(shopRepository.findById(1L)).thenReturn(Optional.of(shop));

        when(shopTaxProfileRepository.save(any(ShopTaxProfileEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName("Maharashtra");
        request.setRegistered(false);

        // Act
        ShopTaxProfileResponse response =
                shopTaxProfileService.createTaxProfile(request);

        // Assert
        assertNotNull(response);
        assertNull(response.gstin());
        assertFalse(response.registered());
        assertEquals("27", response.stateCode());

        verify(shopTaxProfileRepository).save(any(ShopTaxProfileEntity.class));
    }


}

