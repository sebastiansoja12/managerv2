package com.warehouse.billing.invoice.application.service;

import com.warehouse.billing.invoice.application.port.secondary.InvoiceRepository;
import com.warehouse.billing.invoice.domain.exception.InvoiceException;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.commonassets.identificator.InvoiceId;

public class InvoiceFinder {

    private final InvoiceRepository invoiceRepository;

    public InvoiceFinder(final InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public Invoice get(final InvoiceId invoiceId) {
        return this.invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceException(InvoiceException.Reason.NOT_FOUND,
                        "Invoice " + invoiceId.value() + " was not found"));
    }
}
