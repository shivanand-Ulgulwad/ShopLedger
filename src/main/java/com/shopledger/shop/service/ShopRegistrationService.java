package com.shopledger.shop.service;

import com.shopledger.auth.dto.UserInfoResponse;
import com.shopledger.shop.dto.RegisterShopRequest;

public interface ShopRegistrationService {
    public UserInfoResponse registerShop(RegisterShopRequest request);
}
