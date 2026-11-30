package com.warehouse.billing.invoice.domain.vo;

import com.warehouse.billing.invoice.domain.exception.InvoiceException;
import com.warehouse.commonassets.enumeration.Currency;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ManualInvoiceDetails(LocalDate saleDate, Instant paymentDeadline, InvoiceBuyer buyer,
                                   Currency currency, List<InvoiceLine> lines) {

    public ManualInvoiceDetails {
        lines = List.copyOf(lines);
        if (lines.isEmpty()) {
            throw new InvoiceException(InvoiceException.Reason.INVALID_REQUEST, "Invoice needs at least one line");
        }
        if (buyer.party().name() == null || buyer.party().name().isBlank()) {
            throw new InvoiceException(InvoiceException.Reason.INVALID_REQUEST, "Invoice needs a buyer name");
        }
    }
}
