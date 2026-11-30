package com.warehouse.billing.invoice.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.Currency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record ManualInvoiceApiRequest(@NotNull LocalDate saleDate,
                                      LocalDate paymentDueDate,
                                      @NotNull @Valid InvoiceBuyerApiRequest buyer,
                                      @NotNull Currency currency,
                                      @NotEmpty @Size(max = 100) List<@Valid ManualInvoiceLineApiRequest> lines) {
}
