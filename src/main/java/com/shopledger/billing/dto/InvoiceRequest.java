
package com.shopledger.billing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class InvoiceRequest {

    @NotNull(message = "Invoice date is required")
    private LocalDate invoiceDate;

    @NotNull(message = "Place of supply state code is required")
    @Pattern(
            regexp = "^[0-9]{2}$",
            message = "Place of supply state code must contain exactly 2 digits"
    )
    private String placeOfSupplyStateCode;

    @NotEmpty(message = "Invoice must contain at least one item")
    @Size(max = 100, message = "Invoice cannot contain more than 100 items")
    @Valid
    private List<InvoiceItemRequest> items;
}
