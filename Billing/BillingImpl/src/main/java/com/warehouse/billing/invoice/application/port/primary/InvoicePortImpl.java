package com.warehouse.billing.invoice.application.port.primary;

import com.warehouse.billing.invoice.application.port.primary.command.CancelInvoiceCommand;
import com.warehouse.billing.invoice.application.port.primary.command.FindInvoicesCommand;
import com.warehouse.billing.invoice.application.port.primary.command.IssueCorrectionCommand;
import com.warehouse.billing.invoice.application.port.primary.command.IssueInvoiceCommand;
import com.warehouse.billing.invoice.application.port.primary.command.MarkInvoicePaidCommand;
import com.warehouse.billing.invoice.application.port.primary.result.InvoicePage;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceDocumentServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceRepository;
import com.warehouse.billing.invoice.application.service.CorrectionInvoiceIssuer;
import com.warehouse.billing.invoice.application.service.InvoiceIssuer;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceStatus;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.billing.invoice.domain.vo.InvoiceDocument;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.domain.model.Payment;
import com.warehouse.commonassets.identificator.InvoiceId;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public class InvoicePortImpl implements InvoicePort {

    private final InvoiceIssuer invoiceIssuer;

    private final CorrectionInvoiceIssuer correctionInvoiceIssuer;

    private final InvoiceRepository invoiceRepository;

    private final InvoiceDocumentServicePort invoiceDocumentServicePort;

    private final PaymentPort paymentPort;

    public InvoicePortImpl(final InvoiceIssuer invoiceIssuer,
                           final CorrectionInvoiceIssuer correctionInvoiceIssuer,
                           final InvoiceRepository invoiceRepository,
                           final InvoiceDocumentServicePort invoiceDocumentServicePort,
                           final PaymentPort paymentPort) {
        this.invoiceIssuer = invoiceIssuer;
        this.correctionInvoiceIssuer = correctionInvoiceIssuer;
        this.invoiceRepository = invoiceRepository;
        this.invoiceDocumentServicePort = invoiceDocumentServicePort;
        this.paymentPort = paymentPort;
    }

    @Override
    @Transactional
    public void issue(final IssueInvoiceCommand command) {
        this.invoiceIssuer.issue(command.priceQuoteId());
    }

    @Override
    @Transactional
    public void markPaid(final MarkInvoicePaidCommand command) {
        final Invoice invoice = this.invoiceIssuer.issue(command.priceQuoteId());
        final InvoiceStatus previousStatus = invoice.status();
        invoice.markPaid(command.paymentId(), this.paymentPort.findById(command.paymentId())
                .map(Payment::method)
                .orElse(null), command.paidAt());
        if (previousStatus != invoice.status()) {
            this.invoiceRepository.save(invoice);
        }
    }

    @Override
    @Transactional
    public void cancelUnpaid(final CancelInvoiceCommand command) {
        this.invoiceRepository.findByPriceQuote(command.priceQuoteId(), InvoiceType.INVOICE)
                .filter(invoice -> InvoiceStatus.UNPAID.equals(invoice.status()))
                .ifPresent(invoice -> this.correctionInvoiceIssuer.correct(invoice, command.canceledAt()));
    }

    @Override
    @Transactional
    public void issueCorrection(final IssueCorrectionCommand command) {
        this.correctionInvoiceIssuer.issue(command);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoicePage find(final FindInvoicesCommand command) {
        return this.invoiceRepository.find(command);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Invoice> findById(final InvoiceId invoiceId) {
        return this.invoiceRepository.findById(invoiceId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InvoiceDocument> findDocument(final InvoiceId invoiceId) {
        return this.invoiceRepository.findById(invoiceId)
                .flatMap(Invoice::documentId)
                .flatMap(this.invoiceDocumentServicePort::load);
    }
}
