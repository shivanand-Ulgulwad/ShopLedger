
package com.shopledger.shop.controller;

import com.shopledger.shop.dto.ShopTaxProfileRequest;
import com.shopledger.shop.dto.ShopTaxProfileResponse;
import com.shopledger.shop.service.ShopTaxProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shop/tax-profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('OWNER')")
public class ShopTaxProfileController {

    private final ShopTaxProfileService shopTaxProfileService;

    @PostMapping
    public ResponseEntity<ShopTaxProfileResponse> createTaxProfile(
            @Valid @RequestBody ShopTaxProfileRequest request) {

        ShopTaxProfileResponse response =
                shopTaxProfileService.createTaxProfile(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ShopTaxProfileResponse> getTaxProfile() {

        ShopTaxProfileResponse response =
                shopTaxProfileService.getTaxProfile();

        return ResponseEntity.ok(response);
    }

    @PutMapping
    public ResponseEntity<ShopTaxProfileResponse> updateTaxProfile(
            @Valid @RequestBody ShopTaxProfileRequest request) {

        ShopTaxProfileResponse response =
                shopTaxProfileService.updateTaxProfile(request);

        return ResponseEntity.ok(response);
    }
}


