
package com.shopledger.auth.service;

import com.shopledger.auth.dto.AuthResponse;
import com.shopledger.auth.dto.LoginRequest;
import com.shopledger.auth.dto.UserInfoResponse;
import com.shopledger.common.exception.ApiException;
import com.shopledger.user.entity.UserEntity;
import com.shopledger.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LoginService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse login(LoginRequest request) {

        String shopCode = request.getShopCode().trim().toUpperCase();
        String email = request.getEmail().trim().toLowerCase();

        UserEntity user = userRepository.findForLogin(shopCode, email)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "INVALID_CREDENTIALS",
                        "Invalid shop code, email or password."
                ));

        if (!user.isActive()) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_CREDENTIALS",
                    "Invalid shop code, email or password."
            );
        }

        Instant now = Instant.now();

        if (user.getLockedUntil() != null
                && user.getLockedUntil().isAfter(now)) {

            throw new ApiException(
                    HttpStatus.LOCKED,
                    "ACCOUNT_TEMPORARILY_LOCKED",
                    "Account is temporarily locked. Please try again later."
            );
        }

        if (user.getLockedUntil() != null) {
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {

            int failedAttempts = user.getFailedLoginAttempts() + 1;

            user.setFailedLoginAttempts(failedAttempts);

            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {

                user.setLockedUntil(
                        now.plusSeconds(LOCK_DURATION_MINUTES * 60L)
                );

                throw new ApiException(
                        HttpStatus.LOCKED,
                        "ACCOUNT_TEMPORARILY_LOCKED",
                        "Account is temporarily locked. Please try again later."
                );
            }

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_CREDENTIALS",
                    "Invalid shop code, email or password."
            );
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);

        String accessToken = jwtService.generateAccessToken(user);

        UserInfoResponse userInfo = new UserInfoResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getShop().getShopCode(),
                user.getShop().getName()
        );

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds(),
                userInfo
        );
    }
}
