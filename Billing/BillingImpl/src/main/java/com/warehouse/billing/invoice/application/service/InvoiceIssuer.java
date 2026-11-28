package com.warehouse.billing.invoice.application.service;

import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuthorServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceBuyerServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceNumberSequenceRepository;
import com.warehouse.billing.invoice.application.port.secondary.InvoicePaymentDeadlineServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceRepository;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceSellerServicePort;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.exception.InvoiceException;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.billing.invoice.domain.service.InvoiceFactory;
import com.warehouse.billing.invoice.domain.vo.InvoiceDraft;
import com.warehouse.billing.invoice.domain.vo.InvoiceLine;
import com.warehouse.billing.pricing.application.port.primary.PricingPort;
import com.warehouse.billing.pricing.domain.model.PriceQuote;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Optional;

public class InvoiceIssuer {

    private static final Logger log = LoggerFactory.getLogger(InvoiceIssuer.class);

    private final InvoiceRepository invoiceRepository;

    private final InvoiceNumberSequenceRepository invoiceNumberSequenceRepository;

    private final PricingPort pricingPort;

    private final InvoiceSellerServicePort invoiceSellerServicePort;

    private final InvoiceBuyerServicePort invoiceBuyerServicePort;

    private final InvoicePaymentDeadlineServicePort invoicePaymentDeadlineServicePort;

    private final InvoiceAuthorServicePort invoiceAuthorServicePort;

    private final InvoiceFactory invoiceFactory;

    private final InvoiceRegistration invoiceRegistration;

    public InvoiceIssuer(final InvoiceRepository invoiceRepository,
                         final InvoiceNumberSequenceRepository invoiceNumberSequenceRepository,
                         final PricingPort pricingPort,
                         final InvoiceSellerServicePort invoiceSellerServicePort,
                         final InvoiceBuyerServicePort invoiceBuyerServicePort,
                         final InvoicePaymentDeadlineServicePort invoicePaymentDeadlineServicePort,
                         final InvoiceAuthorServicePort invoiceAuthorServicePort,
                         final InvoiceFactory invoiceFactory,
                         final InvoiceRegistration invoiceRegistration) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceNumberSequenceRepository = invoiceNumberSequenceRepository;
        this.pricingPort = pricingPort;
        this.invoiceSellerServicePort = invoiceSellerServicePort;
        this.invoiceBuyerServicePort = invoiceBuyerServicePort;
        this.invoicePaymentDeadlineServicePort = invoicePaymentDeadlineServicePort;
        this.invoiceAuthorServicePort = invoiceAuthorServicePort;
        this.invoiceFactory = invoiceFactory;
        this.invoiceRegistration = invoiceRegistration;
    }

    public Invoice issue(final PriceQuoteId priceQuoteId) {
        final Optional<Invoice> issued = this.invoiceRepository.findByPriceQuote(priceQuoteId, InvoiceType.INVOICE);
        if (issued.isPresent()) {
            log.info("Invoice of price quote {} is already issued", priceQuoteId.value());
            return issued.get();
        }
        final PriceQuote quote = this.pricingPort.findQuote(priceQuoteId)
                .orElseThrow(() -> new InvoiceException(InvoiceException.Reason.NOT_FOUND,
                        "Price quote " + priceQuoteId.value() + " was not found"));
        final Instant issuedAt = quote.quotedAt();
        final InvoiceDraft draft = new InvoiceDraft(priceQuoteId, issuedAt,
                issuedAt.plus(this.invoicePaymentDeadlineServicePort.paymentDeadline()),
                this.invoiceSellerServicePort.currentSeller(),
                this.invoiceBuyerServicePort.findBuyer(priceQuoteId, quote.buyerTaxId()),
                quote.currency(), quote.lines().stream()
                .map(line -> new InvoiceLine(line.description(), quote.vatPercent(), line.net(), line.vat(),
                        line.gross()))
                .toList());
        final long sequence = this.invoiceNumberSequenceRepository.next(InvoiceType.INVOICE,
                this.invoiceFactory.period(issuedAt));
        this.invoiceRegistration.register(this.invoiceFactory.create(draft, sequence),
                this.invoiceAuthorServicePort.currentAuthor());
        return this.invoiceRepository.findByPriceQuote(priceQuoteId, InvoiceType.INVOICE)
                .orElseThrow(() -> new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                        "Invoice of price quote " + priceQuoteId.value() + " was not stored"));
    }
}
