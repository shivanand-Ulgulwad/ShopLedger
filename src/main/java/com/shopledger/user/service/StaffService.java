
package com.shopledger.user.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;
import com.shopledger.user.dto.CreateStaffRequest;
import com.shopledger.user.dto.StaffResponse;
import com.shopledger.user.entity.UserEntity;
import com.shopledger.user.enums.UserRole;
import com.shopledger.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final UserRepository userRepository;
    private final ShopRepository shopRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;

    @PreAuthorize("hasRole('OWNER')")
    @Transactional
    public StaffResponse createStaff(CreateStaffRequest request) {

        Long shopId = currentUserService.getCurrentShopId();

        if (request.role() == UserRole.OWNER) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_STAFF_ROLE",
                    "Staff role must be MANAGER or CASHIER"
            );
        }

        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByShop_IdAndEmailIgnoreCase(shopId, email)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "USER_ALREADY_EXISTS",
                    "A user with this email already exists in this shop"
            );
        }

        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "SHOP_NOT_FOUND",
                        "Shop was not found"
                ));

        UserEntity staff = new UserEntity();

        staff.setShop(shop);
        staff.setFullName(request.fullName().trim());
        staff.setEmail(email);
        staff.setPasswordHash(passwordEncoder.encode(request.password()));
        staff.setRole(request.role());

        UserEntity savedStaff = userRepository.save(staff);

        return mapToResponse(savedStaff);
    }

    private StaffResponse mapToResponse(UserEntity user) {

        return new StaffResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
