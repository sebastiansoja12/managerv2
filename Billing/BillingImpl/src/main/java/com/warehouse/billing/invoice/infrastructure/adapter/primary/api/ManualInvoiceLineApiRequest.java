package com.warehouse.billing.invoice.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ManualInvoiceLineApiRequest(@NotBlank @Size(max = 255) String description,
                                          @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal vatPercent,
                                          @NotNull @DecimalMin(value = "0", inclusive = false)
                                          @Digits(integer = 15, fraction = 2) BigDecimal net) {
}
