package com.shopledger.shop.service.impl;

import com.shopledger.shop.dto.RegisterShopRequest;
import com.shopledger.auth.dto.UserInfoResponse;
import com.shopledger.common.exception.ApiException;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;
import com.shopledger.shop.service.ShopRegistrationService;
import com.shopledger.user.entity.UserEntity;
import com.shopledger.user.enums.UserRole;
import com.shopledger.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopRegistrationServiceImpl implements ShopRegistrationService {

    private final ShopRepository shopRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserInfoResponse registerShop(RegisterShopRequest request) {

        String shopCode = request.getShopCode().trim().toUpperCase();

        String email = request.getOwnerEmail().trim().toLowerCase();

        if (shopRepository.existsByShopCode(shopCode)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "SHOP_CODE_ALREADY_EXISTS",
                    "This shop code is already registered."
            );
        }

        ShopEntity shop = new ShopEntity();
        shop.setShopCode(shopCode);
        shop.setName(request.getShopName().trim());
        shop.setPhone(request.getPhone());
        shop.setAddress(request.getAddress());

        ShopEntity savedShop = shopRepository.save(shop);

        UserEntity owner = new UserEntity();
        owner.setShop(savedShop);
        owner.setFullName(request.getOwnerFullName().trim());
        owner.setEmail(email);
        owner.setPasswordHash(passwordEncoder.encode(request.getOwnerPassword()));
        owner.setRole(UserRole.OWNER);

        UserEntity savedOwner = userRepository.save(owner);

        return new UserInfoResponse(
                savedOwner.getId(),
                savedOwner.getFullName(),
                savedOwner.getEmail(),
                savedOwner.getRole(),
                savedShop.getShopCode(),
                savedShop.getName()
        );
    }
}

