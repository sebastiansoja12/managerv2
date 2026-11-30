package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.billing.invoice.application.port.primary.command.FindInvoicesCommand;
import com.warehouse.billing.invoice.application.port.primary.result.InvoicePage;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceNumberSequenceRepository;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceRepository;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceStatus;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.billing.invoice.domain.model.InvoiceFixture;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.YearMonth;
import java.util.Optional;

import static com.warehouse.billing.invoice.domain.model.InvoiceFixture.DOCUMENT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(SpringExtension.class)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = InvoicePersistenceTestConfiguration.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class InvoicePersistenceIntegrationTest {

    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private InvoiceNumberSequenceRepository invoiceNumberSequenceRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @AfterEach
    void resetOperator() {
        InvoicePersistenceTestConfiguration.CURRENT_OPERATOR.set(InvoicePersistenceTestConfiguration.OPERATOR_ID);
    }

    @Test
    void shouldStoreInvoiceWithLinesAndFindItByPriceQuote() {
        final TransactionTemplate transaction = new TransactionTemplate(this.transactionManager);
        final Invoice invoice = InvoiceFixture.invoice(new PriceQuoteId(31L), 1);
        invoice.attachDocument(DOCUMENT_ID);
        transaction.executeWithoutResult(status -> this.invoiceRepository.save(invoice));

        final Invoice stored = transaction.execute(status ->
                this.invoiceRepository.findByPriceQuote(new PriceQuoteId(31L), InvoiceType.INVOICE).orElseThrow());
        final InvoicePage page = transaction.execute(status ->
                this.invoiceRepository.find(new FindInvoicesCommand(new PriceQuoteId(31L), 0, 10)));

        assertThat(stored.number()).isEqualTo("FV/2026/11/0001");
        assertThat(stored.lines()).hasSize(1);
        assertThat(stored.gross().getAmount()).isEqualByComparingTo("18.45");
        assertThat(stored.buyer()).isEqualTo(invoice.buyer());
        assertThat(stored.seller()).isEqualTo(invoice.seller());
        assertThat(stored.documentId()).contains(DOCUMENT_ID);
        assertThat(stored.status()).isEqualTo(InvoiceStatus.UNPAID);
        assertThat(stored.paymentDeadline()).isEqualTo(invoice.paymentDeadline());
        assertThat(stored.paymentId()).isNull();
        assertThat(this.invoiceRepository.findById(invoice.id())).isPresent();
        assertThat(page.invoices()).extracting(Invoice::id).contains(invoice.id());
    }

    @Test
    void shouldStoreDraftWithoutNumberAndPriceQuote() {
        final TransactionTemplate transaction = new TransactionTemplate(this.transactionManager);
        final Invoice firstDraft = InvoiceFixture.draft();
        final Invoice secondDraft = InvoiceFixture.draft();
        transaction.executeWithoutResult(status -> this.invoiceRepository.save(firstDraft));
        transaction.executeWithoutResult(status -> this.invoiceRepository.save(secondDraft));

        final Invoice stored = transaction.execute(status ->
                this.invoiceRepository.findById(firstDraft.id()).orElseThrow());
        transaction.executeWithoutResult(status -> this.invoiceRepository.delete(stored));
        final Optional<Invoice> discarded = transaction.execute(status ->
                this.invoiceRepository.findById(firstDraft.id()));
        final Optional<Invoice> remaining = transaction.execute(status ->
                this.invoiceRepository.findById(secondDraft.id()));

        assertThat(stored.status()).isEqualTo(InvoiceStatus.DRAFT);
        assertThat(stored.number()).isNull();
        assertThat(stored.priceQuoteId()).isNull();
        assertThat(stored.gross().getAmount()).isEqualByComparingTo("123.00");
        assertThat(discarded).isEmpty();
        assertThat(remaining).isPresent();
    }

    @Test
    void shouldRejectSecondInvoiceOfSameTypeForPriceQuote() {
        final TransactionTemplate transaction = new TransactionTemplate(this.transactionManager);
        transaction.executeWithoutResult(status ->
                this.invoiceRepository.save(InvoiceFixture.invoice(new PriceQuoteId(32L), 2)));

        assertThatThrownBy(() -> transaction.executeWithoutResult(status ->
                this.invoiceRepository.save(InvoiceFixture.invoice(new PriceQuoteId(32L), 3))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldIncrementSequencePerOperatorAndMonth() {
        final TransactionTemplate transaction = new TransactionTemplate(this.transactionManager);

        final Long first = transaction.execute(status ->
                this.invoiceNumberSequenceRepository.next(InvoiceType.INVOICE, NOVEMBER));
        final Long second = transaction.execute(status ->
                this.invoiceNumberSequenceRepository.next(InvoiceType.INVOICE, NOVEMBER));
        final Long correction = transaction.execute(status ->
                this.invoiceNumberSequenceRepository.next(InvoiceType.CORRECTION, NOVEMBER));
        final Long december = transaction.execute(status ->
                this.invoiceNumberSequenceRepository.next(InvoiceType.INVOICE, NOVEMBER.plusMonths(1)));
        InvoicePersistenceTestConfiguration.CURRENT_OPERATOR.set(OperatorId.of(11L));
        final Long otherOperator = transaction.execute(status ->
                this.invoiceNumberSequenceRepository.next(InvoiceType.INVOICE, NOVEMBER));

        assertThat(first).isEqualTo(1L);
        assertThat(second).isEqualTo(2L);
        assertThat(correction).isEqualTo(1L);
        assertThat(december).isEqualTo(1L);
        assertThat(otherOperator).isEqualTo(1L);
    }
}
