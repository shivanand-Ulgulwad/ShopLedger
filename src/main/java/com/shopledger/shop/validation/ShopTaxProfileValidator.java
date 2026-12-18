package com.shopledger.shop.validation;

import com.shopledger.shop.dto.ShopTaxProfileRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class ShopTaxProfileValidator
        implements ConstraintValidator<ValidShopTaxProfile, ShopTaxProfileRequest> {

    private static final Pattern GSTIN_PATTERN = Pattern.compile(
            "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$"
    );

    @Override
    public boolean isValid(
            ShopTaxProfileRequest request,
            ConstraintValidatorContext context
    ) {

        if (request == null) {
            return true;
        }

        if (Boolean.TRUE.equals(request.getRegistered())) {

            if (request.getGstin() == null ||
                    request.getGstin().isBlank()) {
                return false;
            }

            return GSTIN_PATTERN.matcher(
                    request.getGstin().trim().toUpperCase()
            ).matches();
        }

        return true;
    }
}
