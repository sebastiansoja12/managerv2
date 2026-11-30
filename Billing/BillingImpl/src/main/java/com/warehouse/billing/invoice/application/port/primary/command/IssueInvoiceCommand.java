package com.warehouse.billing.invoice.application.port.primary.command;

import com.warehouse.commonassets.identificator.PriceQuoteId;

public record IssueInvoiceCommand(PriceQuoteId priceQuoteId) {
}
