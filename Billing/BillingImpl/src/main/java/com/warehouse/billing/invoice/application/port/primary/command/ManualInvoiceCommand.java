package com.warehouse.billing.invoice.application.port.primary.command;

import com.warehouse.billing.invoice.domain.vo.InvoiceParty;
import com.warehouse.billing.invoice.domain.vo.ManualInvoiceLine;
import com.warehouse.commonassets.enumeration.Currency;

import java.time.LocalDate;
import java.util.List;

public record ManualInvoiceCommand(LocalDate saleDate,
                                   LocalDate paymentDueDate,
                                   InvoiceParty buyer,
                                   Currency currency,
                                   List<ManualInvoiceLine> lines) {
}
