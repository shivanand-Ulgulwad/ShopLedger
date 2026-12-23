
package com.shopledger.shop.service.impl;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.shop.dto.ShopTaxProfileRequest;
import com.shopledger.shop.dto.ShopTaxProfileResponse;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.entity.ShopTaxProfileEntity;
import com.shopledger.shop.repository.ShopRepository;
import com.shopledger.shop.repository.ShopTaxProfileRepository;
import com.shopledger.shop.service.ShopTaxProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopTaxProfileServiceImpl implements ShopTaxProfileService {

    private final ShopTaxProfileRepository shopTaxProfileRepository;
    private final ShopRepository shopRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public ShopTaxProfileResponse createTaxProfile(ShopTaxProfileRequest request) {

        Long shopId = currentUserService.getCurrentShopId();

        if (shopTaxProfileRepository.findByShop_Id(shopId).isPresent()) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "SHOP_TAX_PROFILE_ALREADY_EXISTS",
                    "Tax profile already exists for this shop"
            );
        }

        ShopEntity shop = getCurrentShop(shopId);

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();
        taxProfile.setShop(shop);
        taxProfile.setGstin(normalizeGstin(request.getGstin()));
        taxProfile.setStateCode(request.getStateCode());
        taxProfile.setStateName(request.getStateName());
        taxProfile.setRegistered(Boolean.TRUE.equals(request.getRegistered()));

        ShopTaxProfileEntity saved =
                shopTaxProfileRepository.save(taxProfile);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ShopTaxProfileResponse getTaxProfile() {

        Long shopId = currentUserService.getCurrentShopId();

        ShopTaxProfileEntity taxProfile = shopTaxProfileRepository
                .findByShop_Id(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "SHOP_TAX_PROFILE_NOT_FOUND",
                        "Tax profile not found for this shop"
                ));

        return mapToResponse(taxProfile);
    }

    @Override
    @Transactional
    public ShopTaxProfileResponse updateTaxProfile(ShopTaxProfileRequest request) {

        Long shopId = currentUserService.getCurrentShopId();

        ShopTaxProfileEntity taxProfile = shopTaxProfileRepository
                .findByShop_Id(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "SHOP_TAX_PROFILE_NOT_FOUND",
                        "Tax profile not found for this shop"
                ));

        taxProfile.setGstin(normalizeGstin(request.getGstin()));
        taxProfile.setStateCode(request.getStateCode());
        taxProfile.setStateName(request.getStateName());
        taxProfile.setRegistered(Boolean.TRUE.equals(request.getRegistered()));

        ShopTaxProfileEntity updated =
                shopTaxProfileRepository.save(taxProfile);

        return mapToResponse(updated);
    }

    private ShopEntity getCurrentShop(Long shopId) {
        return shopRepository.findById(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "SHOP_NOT_FOUND",
                        "Shop not found"
                ));
    }

    private String normalizeGstin(String gstin) {
        if (gstin == null || gstin.isBlank()) {
            return null;
        }

        return gstin.trim().toUpperCase(java.util.Locale.ROOT);
    }

    private ShopTaxProfileResponse mapToResponse(
            ShopTaxProfileEntity taxProfile) {

        return new ShopTaxProfileResponse(
                taxProfile.getId(),
                taxProfile.getGstin(),
                taxProfile.getStateCode(),
                taxProfile.getStateName(),
                taxProfile.isRegistered()
        );
    }
}

