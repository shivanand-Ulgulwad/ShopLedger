
package com.shopledger.shop.validation;

import com.shopledger.shop.dto.ShopTaxProfileRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Locale;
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

        if (!Boolean.TRUE.equals(request.getRegistered())) {
            return true;
        }

        String gstin = request.getGstin();

        if (gstin == null || gstin.isBlank()) {
            return addGstinViolation(context, "GSTIN is required for registered shops");
        }

        boolean valid = GSTIN_PATTERN.matcher(
                gstin.trim().toUpperCase(Locale.ROOT)
        ).matches();

        if (!valid) {
            return addGstinViolation(context, "Invalid GSTIN format");
        }

        return true;
    }

    private boolean addGstinViolation(
            ConstraintValidatorContext context,
            String message
    ) {
        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode("gstin")
                .addConstraintViolation();

        return false;
    }
}
