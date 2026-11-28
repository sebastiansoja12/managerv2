package com.warehouse.billing.invoice.application.service;

import com.warehouse.billing.invoice.application.port.primary.command.ManualInvoiceCommand;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceBuyerServicePort;
import com.warehouse.billing.invoice.domain.service.InvoiceFactory;
import com.warehouse.billing.invoice.domain.vo.ManualInvoiceDetails;
import com.warehouse.billing.invoice.domain.vo.ManualInvoiceLine;

import java.util.Optional;

public class ManualInvoiceDetailsResolver {

    private final InvoiceBuyerServicePort invoiceBuyerServicePort;

    private final InvoiceFactory invoiceFactory;

    public ManualInvoiceDetailsResolver(final InvoiceBuyerServicePort invoiceBuyerServicePort,
                                        final InvoiceFactory invoiceFactory) {
        this.invoiceBuyerServicePort = invoiceBuyerServicePort;
        this.invoiceFactory = invoiceFactory;
    }

    public ManualInvoiceDetails resolve(final ManualInvoiceCommand command) {
        return new ManualInvoiceDetails(command.saleDate(),
                Optional.ofNullable(command.paymentDueDate()).map(this.invoiceFactory::paymentDeadline).orElse(null),
                this.invoiceBuyerServicePort.manualBuyer(command.buyer()), command.currency(),
                command.lines().stream().map(ManualInvoiceLine::toInvoiceLine).toList());
    }
}
