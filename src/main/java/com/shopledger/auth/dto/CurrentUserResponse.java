package com.shopledger.auth.dto;


public record CurrentUserResponse(
        Long id,
        String fullName,
        String email,
        String role
) {
}
