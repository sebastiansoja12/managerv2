package com.warehouse.billing.invoice.application.port.primary.command;

import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.identificator.PriceQuoteId;

import java.time.Instant;

public record MarkInvoicePaidCommand(PriceQuoteId priceQuoteId, PaymentId paymentId, Instant paidAt) {
}
