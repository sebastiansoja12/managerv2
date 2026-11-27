package com.warehouse.billing.invoice.application.listener;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceStatus;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.event.InvoiceIssued;
import com.warehouse.billing.invoice.domain.vo.InvoiceSnapshot;
import com.warehouse.billing.invoice.infrastructure.adapter.secondary.InvoiceAuditLogServiceAdapter;
import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.identificator.InvoiceId;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.model.Money;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class InvoiceAuditLogListenerTest {

    private static final Instant NOW = Instant.parse("2026-11-24T12:00:00Z");

    private static final String BUYER_EMAIL = "faktury@sklep.pl";

    private final IntegrationEventPublisher integrationEventPublisher = mock(IntegrationEventPublisher.class);

    private final InvoiceAuditLogListener listener = new InvoiceAuditLogListener(
            new InvoiceAuditLogServiceAdapter(this.integrationEventPublisher));

    @Test
    void shouldRecordIssuedInvoice() {
        this.listener.handle(new InvoiceIssued(new InvoiceSnapshot(new InvoiceId(8L), "FV/2026/11/1",
                InvoiceType.INVOICE, InvoiceStatus.UNPAID, null, new PaymentId(1L), new PriceQuoteId(20L), gross(), null,
                BUYER_EMAIL, "pl",
                UUID.randomUUID()), NOW));

        final AuditLogEntryData entry = recordedEntry();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.INVOICE);
        assertThat(entry.resourceId()).isEqualTo(new AuditLogResourceIdDto("8"));
        assertThat(entry.action()).isEqualTo("ISSUED");
        assertThat(entry.changes()).containsExactly(
                new AuditLogChangeDto("number", null, "FV/2026/11/1"),
                new AuditLogChangeDto("type", null, "INVOICE"),
                new AuditLogChangeDto("paymentId", null, "1"));
    }

    @Test
    void shouldRecordIssuedCorrectionWithoutBuyerData() {
        this.listener.handle(new InvoiceIssued(new InvoiceSnapshot(new InvoiceId(9L), "KOR/2026/12/1",
                InvoiceType.CORRECTION, InvoiceStatus.ISSUED, new InvoiceId(8L), new PaymentId(1L),
                new PriceQuoteId(20L), gross(), null, BUYER_EMAIL, "pl", UUID.randomUUID()), NOW));

        final AuditLogEntryData entry = recordedEntry();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.INVOICE);
        assertThat(entry.action()).isEqualTo("CORRECTION_ISSUED");
        assertThat(entry.changes()).contains(new AuditLogChangeDto("type", null, "CORRECTION"),
                new AuditLogChangeDto("correctedInvoiceId", null, "8"));
        assertThat(entry.changes()).extracting(AuditLogChangeDto::currentValue).doesNotContain(BUYER_EMAIL, "pl");
    }

    private AuditLogEntryData recordedEntry() {
        final ArgumentCaptor<AuditLogEntryIntegrationEvent> event =
                ArgumentCaptor.forClass(AuditLogEntryIntegrationEvent.class);
        verify(this.integrationEventPublisher).publish(event.capture());
        return event.getValue().payload();
    }

    private Money gross() {
        return Money.from(new BigDecimal("18.45"), Currency.PLN);
    }
}
