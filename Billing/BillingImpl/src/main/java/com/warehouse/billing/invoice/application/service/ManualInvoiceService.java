package com.warehouse.billing.invoice.application.service;

import com.warehouse.billing.invoice.application.port.primary.command.ManualInvoiceCommand;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuthorServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceNumberSequenceRepository;
import com.warehouse.billing.invoice.application.port.secondary.InvoicePaymentDeadlineServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceRepository;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceSellerServicePort;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.billing.invoice.domain.service.InvoiceFactory;
import com.warehouse.commonassets.identificator.InvoiceId;

public class ManualInvoiceService {

    private final InvoiceRepository invoiceRepository;

    private final InvoiceFinder invoiceFinder;

    private final ManualInvoiceDetailsResolver manualInvoiceDetailsResolver;

    private final InvoiceNumberSequenceRepository invoiceNumberSequenceRepository;

    private final InvoiceSellerServicePort invoiceSellerServicePort;

    private final InvoicePaymentDeadlineServicePort invoicePaymentDeadlineServicePort;

    private final InvoiceAuthorServicePort invoiceAuthorServicePort;

    private final InvoiceFactory invoiceFactory;

    private final InvoiceRegistration invoiceRegistration;

    public ManualInvoiceService(final InvoiceRepository invoiceRepository,
                                final InvoiceFinder invoiceFinder,
                                final ManualInvoiceDetailsResolver manualInvoiceDetailsResolver,
                                final InvoiceNumberSequenceRepository invoiceNumberSequenceRepository,
                                final InvoiceSellerServicePort invoiceSellerServicePort,
                                final InvoicePaymentDeadlineServicePort invoicePaymentDeadlineServicePort,
                                final InvoiceAuthorServicePort invoiceAuthorServicePort,
                                final InvoiceFactory invoiceFactory,
                                final InvoiceRegistration invoiceRegistration) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceFinder = invoiceFinder;
        this.manualInvoiceDetailsResolver = manualInvoiceDetailsResolver;
        this.invoiceNumberSequenceRepository = invoiceNumberSequenceRepository;
        this.invoiceSellerServicePort = invoiceSellerServicePort;
        this.invoicePaymentDeadlineServicePort = invoicePaymentDeadlineServicePort;
        this.invoiceAuthorServicePort = invoiceAuthorServicePort;
        this.invoiceFactory = invoiceFactory;
        this.invoiceRegistration = invoiceRegistration;
    }

    public Invoice createDraft(final ManualInvoiceCommand command) {
        final Invoice invoice = this.invoiceFactory.createDraft(this.manualInvoiceDetailsResolver.resolve(command),
                this.invoiceSellerServicePort.currentSeller());
        this.invoiceRepository.save(invoice);
        return invoice;
    }

    public Invoice changeDraft(final InvoiceId invoiceId, final ManualInvoiceCommand command) {
        final Invoice invoice = this.invoiceFinder.get(invoiceId);
        invoice.changeDraft(this.manualInvoiceDetailsResolver.resolve(command));
        this.invoiceRepository.save(invoice);
        return invoice;
    }

    public Invoice issueDraft(final InvoiceId invoiceId) {
        final Invoice invoice = this.invoiceFinder.get(invoiceId);
        final long sequence = this.invoiceNumberSequenceRepository.next(InvoiceType.INVOICE,
                this.invoiceFactory.currentPeriod());
        this.invoiceFactory.issueDraft(invoice, this.invoiceSellerServicePort.currentSeller(),
                this.invoicePaymentDeadlineServicePort.paymentDeadline(), sequence);
        this.invoiceRegistration.register(invoice, this.invoiceAuthorServicePort.currentAuthor());
        return invoice;
    }

    public void discardDraft(final InvoiceId invoiceId) {
        final Invoice invoice = this.invoiceFinder.get(invoiceId);
        invoice.discardDraft();
        this.invoiceRepository.delete(invoice);
    }
}
