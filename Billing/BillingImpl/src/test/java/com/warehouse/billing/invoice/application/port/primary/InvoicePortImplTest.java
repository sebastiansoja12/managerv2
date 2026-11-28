package com.warehouse.billing.invoice.application.port.primary;

import com.warehouse.billing.invoice.application.port.primary.command.CancelInvoiceCommand;
import com.warehouse.billing.invoice.application.port.primary.command.IssueCorrectionCommand;
import com.warehouse.billing.invoice.application.port.primary.command.IssueInvoiceCommand;
import com.warehouse.billing.invoice.application.port.primary.command.MarkInvoicePaidCommand;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuthorServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceBuyerServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceDocumentServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoicePaymentDeadlineServicePort;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceSellerServicePort;
import com.warehouse.billing.invoice.application.service.CorrectionInvoiceIssuer;
import com.warehouse.billing.invoice.application.service.InvoiceIssuer;
import com.warehouse.billing.invoice.application.service.InvoiceRegistration;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceStatus;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.event.InvoiceIssued;
import com.warehouse.billing.invoice.domain.exception.InvoiceException;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.billing.invoice.domain.service.InvoiceFactory;
import com.warehouse.billing.invoice.domain.service.InvoiceNumberFormatter;
import com.warehouse.billing.invoice.domain.vo.InvoiceLine;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.domain.enumeration.PaymentMethod;
import com.warehouse.billing.pricing.application.port.primary.PricingPort;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.billing.invoice.application.port.primary.command.InvoicePaymentCommand;
import com.warehouse.billing.invoice.application.port.primary.command.ManualInvoiceCommand;
import com.warehouse.billing.invoice.application.service.InvoiceFinder;
import com.warehouse.billing.invoice.application.service.InvoicePaymentRecorder;
import com.warehouse.billing.invoice.application.service.ManualInvoiceDetailsResolver;
import com.warehouse.billing.invoice.application.service.ManualInvoiceService;
import com.warehouse.billing.invoice.domain.vo.InvoiceBuyer;
import com.warehouse.billing.invoice.domain.vo.InvoiceParty;
import com.warehouse.billing.invoice.domain.vo.ManualInvoiceLine;
import com.warehouse.billing.payment.application.port.primary.command.ChangeManualPaymentCommand;
import com.warehouse.billing.payment.application.port.primary.command.RecordManualPaymentCommand;
import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.model.Money;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.BUYER_TAX_ID;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.DOCUMENT_ID;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.PAID_AT;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.PAYMENT_ID;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.PRICE_QUOTE_ID;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.REFUNDED_AT;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.USER_ID;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.buyer;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.paidAtCounter;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.quote;
import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.seller;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InvoicePortImplTest {

    private static final OperatorId OPERATOR_A = OperatorId.of(10L);

    private static final OperatorId OPERATOR_B = OperatorId.of(11L);

    private static final Duration PAYMENT_DEADLINE = Duration.ofHours(72);

    private final AtomicReference<OperatorId> currentOperator = new AtomicReference<>(OPERATOR_A);

    private InMemoryInvoiceRepository invoiceRepository;

    private PricingPort pricingPort;

    private InvoiceDocumentServicePort invoiceDocumentServicePort;

    private DomainEventPublisher domainEventPublisher;

    private PaymentPort paymentPort;

    private InvoicePortImpl invoicePort;

    @BeforeEach
    void setUp() {
        this.invoiceRepository = new InMemoryInvoiceRepository();
        final InMemoryInvoiceNumberSequenceRepository sequenceRepository =
                new InMemoryInvoiceNumberSequenceRepository(this.currentOperator::get);
        final PaymentPort paymentPort = mock(PaymentPort.class);
        this.paymentPort = paymentPort;
        this.pricingPort = mock(PricingPort.class);
        this.invoiceDocumentServicePort = mock(InvoiceDocumentServicePort.class);
        this.domainEventPublisher = mock(DomainEventPublisher.class);
        final InvoiceSellerServicePort sellerServicePort = mock(InvoiceSellerServicePort.class);
        final InvoiceBuyerServicePort buyerServicePort = mock(InvoiceBuyerServicePort.class);
        final InvoicePaymentDeadlineServicePort deadlineServicePort = mock(InvoicePaymentDeadlineServicePort.class);
        final InvoiceAuthorServicePort authorServicePort = mock(InvoiceAuthorServicePort.class);
        when(authorServicePort.currentAuthor()).thenReturn(USER_ID);
        final Clock clock = Clock.fixed(Instant.parse("2026-11-24T12:05:00Z"), ZoneOffset.UTC);
        when(sellerServicePort.currentSeller()).thenReturn(seller());
        when(buyerServicePort.findBuyer(any(PriceQuoteId.class), eq(BUYER_TAX_ID))).thenReturn(buyer());
        when(deadlineServicePort.paymentDeadline()).thenReturn(PAYMENT_DEADLINE);
        when(buyerServicePort.manualBuyer(any(InvoiceParty.class)))
                .thenAnswer(invocation -> new InvoiceBuyer(invocation.getArgument(0), "pl"));
        when(this.invoiceDocumentServicePort.store(any(Invoice.class), any())).thenReturn(DOCUMENT_ID);
        when(paymentPort.findById(PAYMENT_ID)).thenReturn(Optional.of(paidAtCounter(PAYMENT_ID, PRICE_QUOTE_ID,
                PAID_AT)));
        when(this.pricingPort.findQuote(PRICE_QUOTE_ID)).thenReturn(Optional.of(quote(PRICE_QUOTE_ID)));
        final InvoiceFactory invoiceFactory = new InvoiceFactory(new InvoiceNumberFormatter(),
                ZoneId.of("Europe/Warsaw"), clock);
        final InvoiceRegistration invoiceRegistration = new InvoiceRegistration(this.invoiceRepository,
                this.invoiceDocumentServicePort, this.domainEventPublisher, clock);
        final InvoiceIssuer invoiceIssuer = new InvoiceIssuer(this.invoiceRepository, sequenceRepository,
                this.pricingPort, sellerServicePort, buyerServicePort, deadlineServicePort, authorServicePort,
                invoiceFactory, invoiceRegistration);
        final InvoiceFinder invoiceFinder = new InvoiceFinder(this.invoiceRepository);
        this.invoicePort = new InvoicePortImpl(invoiceIssuer,
                new CorrectionInvoiceIssuer(this.invoiceRepository, sequenceRepository, paymentPort,
                        invoiceFactory, invoiceRegistration, invoiceIssuer, authorServicePort),
                this.invoiceRepository, this.invoiceDocumentServicePort, paymentPort,
                new ManualInvoiceService(this.invoiceRepository, invoiceFinder,
                        new ManualInvoiceDetailsResolver(buyerServicePort, invoiceFactory), sequenceRepository,
                        sellerServicePort, deadlineServicePort, authorServicePort, invoiceFactory,
                        invoiceRegistration),
                new InvoicePaymentRecorder(this.invoiceRepository, invoiceFinder, paymentPort));
    }

    @Test
    void shouldCreateDraftWithoutNumberAndComputeVat() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));

        assertThat(draft.status()).isEqualTo(InvoiceStatus.DRAFT);
        assertThat(draft.number()).isNull();
        assertThat(draft.priceQuoteId()).isNull();
        assertThat(draft.buyer().name()).isEqualTo("Hurtownia Nowak");
        assertThat(draft.vat().getAmount()).isEqualByComparingTo("23.00");
        assertThat(draft.gross().getAmount()).isEqualByComparingTo("123.00");
        assertThat(draft.paymentDeadline()).isEqualTo(Instant.parse("2026-12-10T22:59:59Z"));
        assertThat(draft.documentId()).isEmpty();
        verify(this.domainEventPublisher, times(0)).publish(any());
    }

    @Test
    void shouldChangeDraftLines() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));

        this.invoicePort.changeDraft(draft.id(), manualInvoice("200.00"));

        assertThat(this.invoiceRepository.findById(draft.id()).orElseThrow().gross().getAmount())
                .isEqualByComparingTo("246.00");
    }

    @Test
    void shouldIssueDraftWithNumberAndDocument() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));

        final Invoice issued = this.invoicePort.issueDraft(draft.id());

        assertThat(issued.status()).isEqualTo(InvoiceStatus.UNPAID);
        assertThat(issued.number()).isEqualTo("FV/2026/11/0001");
        assertThat(issued.issueDate()).isEqualTo(LocalDate.of(2026, 11, 24));
        assertThat(issued.documentId()).contains(DOCUMENT_ID);
        verify(this.domainEventPublisher).publish(isA(InvoiceIssued.class));
    }

    @Test
    void shouldUseConfiguredDeadlineWhenDraftHasNoDueDate() {
        final Invoice draft = this.invoicePort.createDraft(new ManualInvoiceCommand(LocalDate.of(2026, 11, 20), null,
                manualBuyer(), Currency.PLN, List.of(manualLine("100.00"))));

        final Invoice issued = this.invoicePort.issueDraft(draft.id());

        assertThat(issued.paymentDeadline()).isEqualTo(Instant.parse("2026-11-24T12:05:00Z").plus(PAYMENT_DEADLINE));
    }

    @Test
    void shouldRejectEditingIssuedInvoice() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));
        this.invoicePort.issueDraft(draft.id());

        assertThatThrownBy(() -> this.invoicePort.changeDraft(draft.id(), manualInvoice("200.00")))
                .isInstanceOfSatisfying(InvoiceException.class, exception ->
                        assertThat(exception.reason()).isEqualTo(InvoiceException.Reason.ILLEGAL_STATE));
    }

    @Test
    void shouldRejectDraftWithoutLines() {
        assertThatThrownBy(() -> this.invoicePort.createDraft(new ManualInvoiceCommand(LocalDate.of(2026, 11, 20),
                null, manualBuyer(), Currency.PLN, List.of())))
                .isInstanceOfSatisfying(InvoiceException.class, exception ->
                        assertThat(exception.reason()).isEqualTo(InvoiceException.Reason.INVALID_REQUEST));
    }

    @Test
    void shouldDiscardDraft() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));

        this.invoicePort.discardDraft(draft.id());

        assertThat(this.invoiceRepository.findById(draft.id())).isEmpty();
    }

    @Test
    void shouldRejectDiscardingIssuedInvoice() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));
        this.invoicePort.issueDraft(draft.id());

        assertThatThrownBy(() -> this.invoicePort.discardDraft(draft.id()))
                .isInstanceOf(InvoiceException.class);
        assertThat(this.invoiceRepository.findById(draft.id())).isPresent();
    }

    @Test
    void shouldRecordManualPaymentOfIssuedInvoice() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));
        this.invoicePort.issueDraft(draft.id());

        final Invoice paid = this.invoicePort.recordPayment(
                new InvoicePaymentCommand(draft.id(), PaymentMethod.BANK_TRANSFER, PAID_AT));

        assertThat(paid.status()).isEqualTo(InvoiceStatus.PAID);
        assertThat(paid.paymentMethod()).isEqualTo(PaymentMethod.BANK_TRANSFER);
        assertThat(paid.paidAt()).isEqualTo(PAID_AT);
        final ArgumentCaptor<RecordManualPaymentCommand> command =
                ArgumentCaptor.forClass(RecordManualPaymentCommand.class);
        verify(this.paymentPort).recordManualPayment(command.capture());
        assertThat(command.getValue().paymentId()).isEqualTo(paid.paymentId());
        assertThat(command.getValue().invoiceId()).isEqualTo(draft.id());
        assertThat(command.getValue().amount().getAmount()).isEqualByComparingTo("123.00");
    }

    @Test
    void shouldChangeManualPaymentOfPaidInvoice() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));
        this.invoicePort.issueDraft(draft.id());
        final Invoice paid = this.invoicePort.recordPayment(
                new InvoicePaymentCommand(draft.id(), PaymentMethod.BANK_TRANSFER, PAID_AT));

        final Invoice changed = this.invoicePort.changePayment(
                new InvoicePaymentCommand(draft.id(), PaymentMethod.CASH, REFUNDED_AT));

        assertThat(changed.paymentMethod()).isEqualTo(PaymentMethod.CASH);
        assertThat(changed.paidAt()).isEqualTo(REFUNDED_AT);
        verify(this.paymentPort).changeManualPayment(
                new ChangeManualPaymentCommand(paid.paymentId(), PaymentMethod.CASH, REFUNDED_AT));
    }

    @Test
    void shouldRejectManualPaymentOfDraft() {
        final Invoice draft = this.invoicePort.createDraft(manualInvoice("100.00"));

        assertThatThrownBy(() -> this.invoicePort.recordPayment(
                new InvoicePaymentCommand(draft.id(), PaymentMethod.CASH, PAID_AT)))
                .isInstanceOf(InvoiceException.class);
        verify(this.paymentPort, times(0)).recordManualPayment(any());
    }

    @Test
    void shouldRejectManualPaymentOfQuoteInvoice() {
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));

        assertThatThrownBy(() -> this.invoicePort.recordPayment(
                new InvoicePaymentCommand(original().id(), PaymentMethod.CASH, PAID_AT)))
                .isInstanceOfSatisfying(InvoiceException.class, exception ->
                        assertThat(exception.reason()).isEqualTo(InvoiceException.Reason.ILLEGAL_STATE));
    }

    @Test
    void shouldIssueUnpaidInvoiceFromQuoteWhenShipmentIsCreated() {
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));

        final Invoice invoice = original();
        assertThat(invoice.number()).isEqualTo("FV/2026/11/0001");
        assertThat(invoice.status()).isEqualTo(InvoiceStatus.UNPAID);
        assertThat(invoice.paymentId()).isNull();
        assertThat(invoice.paymentMethod()).isNull();
        assertThat(invoice.paidAt()).isNull();
        assertThat(invoice.issueDate()).isEqualTo(LocalDate.of(2026, 11, 24));
        assertThat(invoice.saleDate()).isEqualTo(LocalDate.of(2026, 11, 24));
        assertThat(invoice.paymentDeadline()).isEqualTo(PAID_AT.minusSeconds(7200).plus(PAYMENT_DEADLINE));
        assertThat(invoice.lines()).extracting(InvoiceLine::description)
                .containsExactly("Przesyłka standardowa", "Ubezpieczenie");
        assertThat(invoice.gross().getAmount()).isEqualByComparingTo("24.60");
        assertThat(invoice.sellerBankAccount()).isEqualTo("PL61109010140000071219812874");
        assertThat(invoice.buyer().taxId()).isEqualTo(BUYER_TAX_ID);
        assertThat(invoice.documentId()).contains(DOCUMENT_ID);
        verify(this.invoiceDocumentServicePort).store(invoice, USER_ID);
        verify(this.domainEventPublisher).publish(isA(InvoiceIssued.class));
    }

    @Test
    void shouldIssueSingleInvoicePerPriceQuote() {
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));

        assertThat(this.invoiceRepository.all()).hasSize(1);
        verify(this.invoiceDocumentServicePort, times(1)).store(any(Invoice.class), any());
    }

    @Test
    void shouldMarkInvoicePaidWithPaymentMethod() {
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));

        this.invoicePort.markPaid(new MarkInvoicePaidCommand(PRICE_QUOTE_ID, PAYMENT_ID, PAID_AT));
        this.invoicePort.markPaid(new MarkInvoicePaidCommand(PRICE_QUOTE_ID, PAYMENT_ID, PAID_AT));

        final Invoice invoice = original();
        assertThat(this.invoiceRepository.all()).hasSize(1);
        assertThat(invoice.status()).isEqualTo(InvoiceStatus.PAID);
        assertThat(invoice.paymentId()).isEqualTo(PAYMENT_ID);
        assertThat(invoice.paymentMethod()).isEqualTo(PaymentMethod.CASH);
        assertThat(invoice.paidAt()).isEqualTo(PAID_AT);
    }

    @Test
    void shouldIssueAndPayInvoiceWhenPaymentArrivesFirst() {
        this.invoicePort.markPaid(new MarkInvoicePaidCommand(PRICE_QUOTE_ID, PAYMENT_ID, PAID_AT));

        assertThat(this.invoiceRepository.all()).hasSize(1);
        assertThat(original().status()).isEqualTo(InvoiceStatus.PAID);
        verify(this.domainEventPublisher, times(1)).publish(isA(InvoiceIssued.class));
    }

    @Test
    void shouldCorrectUnpaidInvoiceToZeroWhenCanceled() {
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));

        this.invoicePort.cancelUnpaid(new CancelInvoiceCommand(PRICE_QUOTE_ID, REFUNDED_AT));
        this.invoicePort.cancelUnpaid(new CancelInvoiceCommand(PRICE_QUOTE_ID, REFUNDED_AT));

        final Invoice correction = correction();
        assertThat(this.invoiceRepository.all()).hasSize(2);
        assertThat(original().status()).isEqualTo(InvoiceStatus.CORRECTED);
        assertThat(correction.status()).isEqualTo(InvoiceStatus.ISSUED);
        assertThat(correction.number()).isEqualTo("KOR/2026/12/0001");
        assertThat(correction.correctedInvoiceId()).isEqualTo(original().id());
        assertThat(correction.gross().getAmount()).isEqualByComparingTo("-24.60");
    }

    @Test
    void shouldNotCancelPaidInvoice() {
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));
        this.invoicePort.markPaid(new MarkInvoicePaidCommand(PRICE_QUOTE_ID, PAYMENT_ID, PAID_AT));

        this.invoicePort.cancelUnpaid(new CancelInvoiceCommand(PRICE_QUOTE_ID, REFUNDED_AT));

        assertThat(this.invoiceRepository.all()).hasSize(1);
        assertThat(original().status()).isEqualTo(InvoiceStatus.PAID);
    }

    @Test
    void shouldIssueCorrectionOnRefundOfPaidInvoice() {
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));
        this.invoicePort.markPaid(new MarkInvoicePaidCommand(PRICE_QUOTE_ID, PAYMENT_ID, PAID_AT));

        this.invoicePort.issueCorrection(new IssueCorrectionCommand(PAYMENT_ID, REFUNDED_AT));
        this.invoicePort.issueCorrection(new IssueCorrectionCommand(PAYMENT_ID, REFUNDED_AT));

        final Invoice correction = correction();
        assertThat(this.invoiceRepository.all()).hasSize(2);
        assertThat(original().status()).isEqualTo(InvoiceStatus.CORRECTED);
        assertThat(correction.paymentMethod()).isEqualTo(PaymentMethod.CASH);
        assertThat(correction.lines().get(0).net().getAmount()).isEqualByComparingTo("-15.00");
        verify(this.invoiceDocumentServicePort).store(correction, USER_ID);
    }

    @Test
    void shouldRejectPaymentOfCorrectedInvoice() {
        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));
        this.invoicePort.cancelUnpaid(new CancelInvoiceCommand(PRICE_QUOTE_ID, REFUNDED_AT));

        assertThatThrownBy(() -> this.invoicePort.markPaid(
                new MarkInvoicePaidCommand(PRICE_QUOTE_ID, PAYMENT_ID, PAID_AT)))
                .isInstanceOfSatisfying(InvoiceException.class, exception ->
                        assertThat(exception.reason()).isEqualTo(InvoiceException.Reason.ILLEGAL_STATE));
    }

    @Test
    void shouldIncrementSequencePerOperatorAndMonth() {
        quoteAt(new PriceQuoteId(21L), PAID_AT.plusSeconds(60));
        quoteAt(new PriceQuoteId(22L), Instant.parse("2026-11-30T23:30:00Z"));
        quoteAt(new PriceQuoteId(23L), PAID_AT);

        this.invoicePort.issue(new IssueInvoiceCommand(PRICE_QUOTE_ID));
        this.invoicePort.issue(new IssueInvoiceCommand(new PriceQuoteId(21L)));
        this.invoicePort.issue(new IssueInvoiceCommand(new PriceQuoteId(22L)));
        this.currentOperator.set(OPERATOR_B);
        this.invoicePort.issue(new IssueInvoiceCommand(new PriceQuoteId(23L)));

        assertThat(this.invoiceRepository.all()).extracting(Invoice::number)
                .containsExactly("FV/2026/11/0001", "FV/2026/11/0002", "FV/2026/12/0001", "FV/2026/11/0001");
    }

    private static ManualInvoiceCommand manualInvoice(final String net) {
        return new ManualInvoiceCommand(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 10), manualBuyer(),
                Currency.PLN, List.of(manualLine(net)));
    }

    private static ManualInvoiceLine manualLine(final String net) {
        return new ManualInvoiceLine("Usługa magazynowa", new BigDecimal("23"),
                Money.from(new BigDecimal(net), Currency.PLN));
    }

    private static InvoiceParty manualBuyer() {
        return new InvoiceParty("Hurtownia Nowak", BUYER_TAX_ID, "Krótka 2", "30-001", "Kraków", "PL",
                "faktury@nowak.pl");
    }

    private Invoice original() {
        return this.invoiceRepository.findByPriceQuote(PRICE_QUOTE_ID, InvoiceType.INVOICE).orElseThrow();
    }

    private Invoice correction() {
        return this.invoiceRepository.findByPriceQuote(PRICE_QUOTE_ID, InvoiceType.CORRECTION).orElseThrow();
    }

    private void quoteAt(final PriceQuoteId priceQuoteId, final Instant quotedAt) {
        when(this.pricingPort.findQuote(priceQuoteId)).thenReturn(Optional.of(quote(priceQuoteId, quotedAt)));
    }
}
