package com.warehouse.billing.invoice.application.service;

import com.warehouse.billing.invoice.application.port.primary.command.IssueCorrectionCommand;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuthorServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceNumberSequenceRepository;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceRepository;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.exception.InvoiceException;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.billing.invoice.domain.service.InvoiceFactory;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.domain.model.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

public class CorrectionInvoiceIssuer {

    private static final Logger log = LoggerFactory.getLogger(CorrectionInvoiceIssuer.class);

    private final InvoiceRepository invoiceRepository;

    private final InvoiceNumberSequenceRepository invoiceNumberSequenceRepository;

    private final PaymentPort paymentPort;

    private final InvoiceFactory invoiceFactory;

    private final InvoiceRegistration invoiceRegistration;

    private final InvoiceIssuer invoiceIssuer;

    private final InvoiceAuthorServicePort invoiceAuthorServicePort;

    public CorrectionInvoiceIssuer(final InvoiceRepository invoiceRepository,
                                   final InvoiceNumberSequenceRepository invoiceNumberSequenceRepository,
                                   final PaymentPort paymentPort,
                                   final InvoiceFactory invoiceFactory,
                                   final InvoiceRegistration invoiceRegistration,
                                   final InvoiceIssuer invoiceIssuer,
                                   final InvoiceAuthorServicePort invoiceAuthorServicePort) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceNumberSequenceRepository = invoiceNumberSequenceRepository;
        this.paymentPort = paymentPort;
        this.invoiceFactory = invoiceFactory;
        this.invoiceRegistration = invoiceRegistration;
        this.invoiceIssuer = invoiceIssuer;
        this.invoiceAuthorServicePort = invoiceAuthorServicePort;
    }

    public void issue(final IssueCorrectionCommand command) {
        final Payment payment = this.paymentPort.findById(command.paymentId())
                .orElseThrow(() -> new InvoiceException(InvoiceException.Reason.NOT_FOUND,
                        "Payment " + command.paymentId().value() + " was not found"));
        correct(this.invoiceIssuer.issue(payment.priceQuoteId()), command.refundedAt());
    }

    public void correct(final Invoice original, final Instant correctedAt) {
        if (this.invoiceRepository.findByPriceQuote(original.priceQuoteId(), InvoiceType.CORRECTION).isPresent()) {
            log.info("Correction invoice of price quote {} is already issued", original.priceQuoteId().value());
            return;
        }
        final long sequence = this.invoiceNumberSequenceRepository.next(InvoiceType.CORRECTION,
                this.invoiceFactory.period(correctedAt));
        this.invoiceRegistration.register(this.invoiceFactory.createCorrection(original, correctedAt, sequence),
                this.invoiceAuthorServicePort.currentAuthor());
        original.markCorrected();
        this.invoiceRepository.save(original);
    }
}
