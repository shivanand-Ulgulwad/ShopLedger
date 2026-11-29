
package com.shopledger.auth.service;

import com.shopledger.user.entity.UserEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    public UserEntity getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UserEntity user)) {
            throw new IllegalStateException("Authenticated user not found");
        }

        return user;
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public Long getCurrentShopId() {
        return getCurrentUser().getShop().getId();
    }

    public String getCurrentShopCode() {
        return getCurrentUser().getShop().getShopCode();
    }
}
