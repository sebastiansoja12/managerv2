package com.warehouse.billing.invoice.application.port.primary.command;

import com.warehouse.commonassets.identificator.PriceQuoteId;

import java.time.Instant;

public record CancelInvoiceCommand(PriceQuoteId priceQuoteId, Instant canceledAt) {
}
