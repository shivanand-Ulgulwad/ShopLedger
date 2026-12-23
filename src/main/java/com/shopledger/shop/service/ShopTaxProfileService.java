
package com.shopledger.shop.service;

import com.shopledger.shop.dto.ShopTaxProfileRequest;
import com.shopledger.shop.dto.ShopTaxProfileResponse;

public interface ShopTaxProfileService {

    ShopTaxProfileResponse createTaxProfile(ShopTaxProfileRequest request);

    ShopTaxProfileResponse getTaxProfile();

    ShopTaxProfileResponse updateTaxProfile(ShopTaxProfileRequest request);
}
