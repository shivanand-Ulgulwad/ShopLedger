package com.shopledger.shop.dto;

import com.shopledger.shop.validation.ValidShopTaxProfile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ValidShopTaxProfile
public class ShopTaxProfileRequest {

    private String gstin;

    @NotBlank(message = "State code is required")
    @Size(min = 2, max = 2, message = "State code must contain 2 characters")
    @Pattern(regexp = "^[0-9]{2}$", message = "State code must contain exactly 2 digits")
    private String stateCode;

    @NotBlank(message = "State name is required")
    @Size(max = 100, message = "State name cannot exceed 100 characters")
    private String stateName;

    @NotNull(message = "Registration status is required")
    private Boolean registered;
}