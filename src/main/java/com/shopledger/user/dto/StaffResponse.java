
package com.shopledger.user.dto;

import com.shopledger.user.enums.UserRole;

import java.time.Instant;

public record StaffResponse(
        Long id,
        String fullName,
        String email,
        UserRole role,
        boolean active,
        Instant createdAt
) {
}
