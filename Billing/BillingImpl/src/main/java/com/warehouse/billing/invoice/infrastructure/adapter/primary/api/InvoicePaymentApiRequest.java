package com.warehouse.billing.invoice.infrastructure.adapter.primary.api;

import com.warehouse.billing.payment.domain.enumeration.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;

public record InvoicePaymentApiRequest(@NotNull PaymentMethod method,
                                       @NotNull @PastOrPresent Instant paidAt) {
}
