package com.warehouse.billing.invoice.application.service;

import com.warehouse.billing.invoice.application.port.primary.command.InvoicePaymentCommand;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceRepository;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.application.port.primary.command.ChangeManualPaymentCommand;
import com.warehouse.billing.payment.application.port.primary.command.RecordManualPaymentCommand;
import com.warehouse.commonassets.identificator.PaymentId;

public class InvoicePaymentRecorder {

    private final InvoiceRepository invoiceRepository;

    private final InvoiceFinder invoiceFinder;

    private final PaymentPort paymentPort;

    public InvoicePaymentRecorder(final InvoiceRepository invoiceRepository,
                                  final InvoiceFinder invoiceFinder,
                                  final PaymentPort paymentPort) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceFinder = invoiceFinder;
        this.paymentPort = paymentPort;
    }

    public Invoice record(final InvoicePaymentCommand command) {
        final Invoice invoice = this.invoiceFinder.get(command.invoiceId());
        final PaymentId paymentId = PaymentId.nextId();
        invoice.recordManualPayment(paymentId, command.method(), command.paidAt());
        this.paymentPort.recordManualPayment(new RecordManualPaymentCommand(paymentId, invoice.id(), invoice.gross(),
                command.method(), command.paidAt(), invoice.paymentDeadline(), invoice.buyer().taxId()));
        this.invoiceRepository.save(invoice);
        return invoice;
    }

    public Invoice change(final InvoicePaymentCommand command) {
        final Invoice invoice = this.invoiceFinder.get(command.invoiceId());
        invoice.changeManualPayment(command.method(), command.paidAt());
        this.paymentPort.changeManualPayment(new ChangeManualPaymentCommand(invoice.paymentId(), command.method(),
                command.paidAt()));
        this.invoiceRepository.save(invoice);
        return invoice;
    }
}
