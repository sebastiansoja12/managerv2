package com.warehouse.billing.invoice.domain.vo;

import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.identificator.PriceQuoteId;

import java.time.Instant;
import java.util.List;

public record InvoiceDraft(PriceQuoteId priceQuoteId, Instant issuedAt, Instant paymentDeadline,
                           InvoiceSeller seller, InvoiceBuyer buyer, Currency currency, List<InvoiceLine> lines) {

    public InvoiceDraft {
        lines = List.copyOf(lines);
    }
}
