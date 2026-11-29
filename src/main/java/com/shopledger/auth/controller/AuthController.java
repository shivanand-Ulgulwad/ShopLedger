
package com.shopledger.auth.controller;

import com.shopledger.auth.dto.RegisterShopRequest;
import com.shopledger.auth.dto.UserInfoResponse;
import com.shopledger.auth.service.ShopRegistrationService;
import com.shopledger.auth.dto.AuthResponse;
import com.shopledger.auth.dto.LoginRequest;
import com.shopledger.auth.service.LoginService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final ShopRegistrationService shopRegistrationService;
    private final LoginService loginService;

    @PostMapping("/register-shop")
    public ResponseEntity<UserInfoResponse> registerShop(
            @Valid @RequestBody RegisterShopRequest request) {

        UserInfoResponse response =
                shopRegistrationService.registerShop(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = loginService.login(request);

        return ResponseEntity.ok(response);
    }
}
