package com.warehouse.billing.invoice.domain.model;

import com.warehouse.billing.invoice.domain.enumeration.InvoiceStatus;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.exception.InvoiceException;
import com.warehouse.billing.invoice.domain.vo.InvoiceLine;
import com.warehouse.billing.invoice.domain.vo.InvoiceParty;
import com.warehouse.billing.invoice.domain.vo.InvoiceSeller;
import com.warehouse.billing.invoice.domain.vo.ManualInvoiceDetails;
import com.warehouse.billing.invoice.domain.vo.InvoiceSnapshot;
import com.warehouse.billing.payment.domain.enumeration.PaymentMethod;
import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.identificator.InvoiceId;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.model.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public class Invoice {

    private final InvoiceId id;

    private String number;

    private final InvoiceType type;

    private final InvoiceId correctedInvoiceId;

    private final String correctedInvoiceNumber;

    private PaymentId paymentId;

    private final PriceQuoteId priceQuoteId;

    private PaymentMethod paymentMethod;

    private LocalDate issueDate;

    private LocalDate saleDate;

    private InvoiceParty seller;

    private String sellerBankAccount;

    private InvoiceParty buyer;

    private String buyerLanguage;

    private Currency currency;

    private List<InvoiceLine> lines;

    private Instant issuedAt;

    private InvoiceStatus status;

    private Instant paymentDeadline;

    private Instant paidAt;

    private UUID documentId;

    private final Long version;

    public Invoice(final InvoiceId id, final String number, final InvoiceType type,
                   final InvoiceId correctedInvoiceId, final String correctedInvoiceNumber,
                   final PaymentId paymentId, final PriceQuoteId priceQuoteId,
                   final PaymentMethod paymentMethod, final LocalDate issueDate, final LocalDate saleDate,
                   final InvoiceParty seller, final String sellerBankAccount, final InvoiceParty buyer,
                   final String buyerLanguage, final Currency currency, final List<InvoiceLine> lines,
                   final Instant issuedAt, final InvoiceStatus status, final Instant paymentDeadline,
                   final Instant paidAt, final UUID documentId, final Long version) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.correctedInvoiceId = correctedInvoiceId;
        this.correctedInvoiceNumber = correctedInvoiceNumber;
        this.paymentId = paymentId;
        this.priceQuoteId = priceQuoteId;
        this.paymentMethod = paymentMethod;
        this.issueDate = issueDate;
        this.saleDate = saleDate;
        this.seller = seller;
        this.sellerBankAccount = sellerBankAccount;
        this.buyer = buyer;
        this.buyerLanguage = buyerLanguage;
        this.currency = currency;
        this.lines = List.copyOf(lines);
        this.issuedAt = issuedAt;
        this.status = status;
        this.paymentDeadline = paymentDeadline;
        this.paidAt = paidAt;
        this.documentId = documentId;
        this.version = version;
    }

    public void attachDocument(final UUID documentId) {
        if (documentId.equals(this.documentId)) {
            return;
        }
        if (this.documentId != null) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Invoice " + this.number + " already has a document");
        }
        this.documentId = documentId;
    }

    public void markPaid(final PaymentId paymentId, final PaymentMethod paymentMethod, final Instant paidAt) {
        if (InvoiceStatus.PAID.equals(this.status)) {
            return;
        }
        if (!InvoiceStatus.UNPAID.equals(this.status)) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Invoice " + this.number + " in status " + this.status + " cannot be paid");
        }
        this.status = InvoiceStatus.PAID;
        this.paymentId = paymentId;
        this.paymentMethod = paymentMethod;
        this.paidAt = paidAt;
    }

    public void changeDraft(final ManualInvoiceDetails details) {
        if (!InvoiceStatus.DRAFT.equals(this.status)) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Invoice " + this.number + " in status " + this.status + " cannot be edited");
        }
        this.saleDate = details.saleDate();
        this.paymentDeadline = details.paymentDeadline();
        this.buyer = details.buyer().party();
        this.buyerLanguage = details.buyer().language();
        this.currency = details.currency();
        this.lines = details.lines();
    }

    public void discardDraft() {
        if (!InvoiceStatus.DRAFT.equals(this.status)) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Invoice " + this.number + " in status " + this.status + " cannot be discarded");
        }
    }

    public void issueDraft(final String number, final LocalDate issueDate, final Instant issuedAt,
                           final InvoiceSeller seller, final Instant defaultPaymentDeadline) {
        if (!InvoiceStatus.DRAFT.equals(this.status)) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Invoice " + this.number + " in status " + this.status + " cannot be issued");
        }
        this.number = number;
        this.issueDate = issueDate;
        this.issuedAt = issuedAt;
        this.seller = seller.party();
        this.sellerBankAccount = seller.bankAccount();
        if (this.paymentDeadline == null) {
            this.paymentDeadline = defaultPaymentDeadline;
        }
        this.status = InvoiceStatus.UNPAID;
    }

    public void recordManualPayment(final PaymentId paymentId, final PaymentMethod paymentMethod,
                                    final Instant paidAt) {
        requireManual();
        if (!InvoiceStatus.UNPAID.equals(this.status)) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Payment cannot be recorded for invoice " + this.number + " in status " + this.status);
        }
        this.status = InvoiceStatus.PAID;
        this.paymentId = paymentId;
        this.paymentMethod = paymentMethod;
        this.paidAt = paidAt;
    }

    public void changeManualPayment(final PaymentMethod paymentMethod, final Instant paidAt) {
        requireManual();
        if (!InvoiceStatus.PAID.equals(this.status)) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Invoice " + this.number + " in status " + this.status + " has no payment to change");
        }
        this.paymentMethod = paymentMethod;
        this.paidAt = paidAt;
    }

    private void requireManual() {
        if (this.priceQuoteId != null) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Invoice " + this.number + " is settled by the payment of its price quote");
        }
    }

    public void markCorrected() {
        if (!InvoiceType.INVOICE.equals(this.type)) {
            throw new InvoiceException(InvoiceException.Reason.ILLEGAL_STATE,
                    "Correction " + this.number + " cannot be corrected");
        }
        this.status = InvoiceStatus.CORRECTED;
    }

    public InvoiceSnapshot snapshot() {
        return new InvoiceSnapshot(id, number, type, status, correctedInvoiceId, paymentId, priceQuoteId, gross(),
                paymentDeadline, buyer.email(), buyerLanguage, documentId);
    }

    public Money net() {
        return sum(InvoiceLine::net);
    }

    public Money vat() {
        return sum(InvoiceLine::vat);
    }

    public Money gross() {
        return sum(InvoiceLine::gross);
    }

    private Money sum(final Function<InvoiceLine, Money> amount) {
        return lines.stream().map(amount).reduce(Money.from(BigDecimal.ZERO, currency), Money::add);
    }

    public InvoiceId id() {
        return id;
    }

    public String number() {
        return number;
    }

    public InvoiceType type() {
        return type;
    }

    public InvoiceId correctedInvoiceId() {
        return correctedInvoiceId;
    }

    public String correctedInvoiceNumber() {
        return correctedInvoiceNumber;
    }

    public PaymentId paymentId() {
        return paymentId;
    }

    public PriceQuoteId priceQuoteId() {
        return priceQuoteId;
    }

    public PaymentMethod paymentMethod() {
        return paymentMethod;
    }

    public LocalDate issueDate() {
        return issueDate;
    }

    public LocalDate saleDate() {
        return saleDate;
    }

    public InvoiceParty seller() {
        return seller;
    }

    public String sellerBankAccount() {
        return sellerBankAccount;
    }

    public InvoiceParty buyer() {
        return buyer;
    }

    public String buyerLanguage() {
        return buyerLanguage;
    }

    public Currency currency() {
        return currency;
    }

    public List<InvoiceLine> lines() {
        return lines;
    }

    public Instant issuedAt() {
        return issuedAt;
    }

    public InvoiceStatus status() {
        return status;
    }

    public Instant paymentDeadline() {
        return paymentDeadline;
    }

    public Instant paidAt() {
        return paidAt;
    }

    public Optional<UUID> documentId() {
        return Optional.ofNullable(documentId);
    }

    public Long version() {
        return version;
    }
}
