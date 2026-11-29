
package com.shopledger.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterShopRequest {

    @NotBlank(message = "Shop name is required")
    @Size(max = 150, message = "Shop name cannot exceed 150 characters")
    private String shopName;

    @NotBlank(message = "Shop code is required")
    @Size(min = 3, max = 30, message = "Shop code must be between 3 and 30 characters")
    @Pattern(
            regexp = "^[A-Za-z0-9_-]+$",
            message = "Shop code can contain only letters, numbers, hyphens and underscores"
    )
    private String shopCode;

    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phone;

    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;

    @NotBlank(message = "Owner name is required")
    @Size(min = 2, max = 100, message = "Owner name must be between 2 and 100 characters")
    private String ownerFullName;

    @NotBlank(message = "Owner email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String ownerEmail;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String ownerPassword;
}

