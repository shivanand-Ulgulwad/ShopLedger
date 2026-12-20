
package com.shopledger.product.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductTaxDetailRequest {

    @NotNull(message = "Product ID is required")
    @Positive(message = "Product ID must be positive")
    private Long productId;

    @NotBlank(message = "HSN code is required")
    @Size(max = 20, message = "HSN code cannot exceed 20 characters")
    private String hsnCode;

    @NotNull(message = "GST rate is required")
    @DecimalMin(value = "0.00", message = "GST rate cannot be less than 0")
    @DecimalMax(value = "100.00", message = "GST rate cannot exceed 100")
    @Digits(integer = 3, fraction = 2,
            message = "GST rate can have maximum 3 integer digits and 2 decimal places")
    private BigDecimal gstRate;
}

