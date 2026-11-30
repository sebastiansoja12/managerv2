package com.warehouse.billing.payment.application.listener;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.billing.payment.domain.enumeration.PaymentChannel;
import com.warehouse.billing.payment.domain.enumeration.PaymentMethod;
import com.warehouse.billing.payment.domain.enumeration.PaymentStatus;
import com.warehouse.billing.payment.domain.event.LateChargeRefundRejected;
import com.warehouse.billing.payment.domain.event.PaymentPaid;
import com.warehouse.billing.payment.domain.event.PaymentRefundRejected;
import com.warehouse.billing.payment.domain.event.PaymentRefundRequested;
import com.warehouse.billing.payment.domain.event.PaymentRefunded;
import com.warehouse.billing.payment.domain.vo.PaymentSnapshot;
import com.warehouse.billing.payment.infrastructure.adapter.secondary.PaymentAuditLogServiceAdapter;
import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.model.Money;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PaymentAuditLogListenerTest {

    private static final Instant NOW = Instant.parse("2026-11-24T12:00:00Z");

    private final IntegrationEventPublisher integrationEventPublisher = mock(IntegrationEventPublisher.class);

    private final PaymentAuditLogListener listener = new PaymentAuditLogListener(
            new PaymentAuditLogServiceAdapter(this.integrationEventPublisher));

    @Test
    void shouldRecordCounterPaymentWithMethod() {
        this.listener.handle(new PaymentPaid(snapshot(PaymentChannel.COUNTER, PaymentMethod.CASH,
                PaymentStatus.PAID), NOW));

        final AuditLogEntryData entry = recordedEntry();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.PAYMENT);
        assertThat(entry.resourceId()).isEqualTo(new AuditLogResourceIdDto("1"));
        assertThat(entry.action()).isEqualTo("PAID");
        assertThat(entry.changes()).containsExactly(
                new AuditLogChangeDto("status", null, "PAID"),
                new AuditLogChangeDto("channel", null, "COUNTER"),
                new AuditLogChangeDto("method", null, "CASH"),
                new AuditLogChangeDto("priceQuoteId", null, "20"));
    }

    @Test
    void shouldRecordOnlinePaymentWithMethod() {
        this.listener.handle(new PaymentPaid(snapshot(PaymentChannel.ONLINE, PaymentMethod.STRIPE,
                PaymentStatus.PAID), NOW));

        final AuditLogEntryData entry = recordedEntry();
        assertThat(entry.action()).isEqualTo("PAID");
        assertThat(entry.changes()).contains(new AuditLogChangeDto("channel", null, "ONLINE"),
                new AuditLogChangeDto("method", null, "STRIPE"));
    }

    @Test
    void shouldRecordRefundRequest() {
        this.listener.handle(new PaymentRefundRequested(snapshot(PaymentChannel.ONLINE, PaymentMethod.STRIPE,
                PaymentStatus.REFUND_PENDING), NOW));

        final AuditLogEntryData entry = recordedEntry();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.PAYMENT);
        assertThat(entry.action()).isEqualTo("REFUND_REQUESTED");
        assertThat(entry.changes()).contains(new AuditLogChangeDto("status", null, "REFUND_PENDING"));
    }

    @Test
    void shouldRecordRefundWithIdsAndStatusesOnly() {
        this.listener.handle(new PaymentRefunded(snapshot(PaymentChannel.COUNTER, PaymentMethod.CARD,
                PaymentStatus.REFUNDED), NOW));

        final AuditLogEntryData entry = recordedEntry();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.PAYMENT);
        assertThat(entry.action()).isEqualTo("REFUNDED");
        assertThat(entry.changes()).contains(new AuditLogChangeDto("status", null, "REFUNDED"));
        assertThat(entry.changes()).extracting(AuditLogChangeDto::field)
                .containsOnly("status", "channel", "method", "priceQuoteId");
        assertThat(entry.changes()).extracting(AuditLogChangeDto::currentValue).doesNotContain("17.22");
    }

    @Test
    void shouldRecordRejectedRefundWithGatewayErrorCode() {
        this.listener.handle(new PaymentRefundRejected(snapshot(PaymentChannel.ONLINE, PaymentMethod.STRIPE,
                PaymentStatus.PAID), "charge_disputed", NOW));

        final AuditLogEntryData entry = recordedEntry();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.PAYMENT);
        assertThat(entry.action()).isEqualTo("REFUND_REJECTED");
        assertThat(entry.changes()).contains(new AuditLogChangeDto("status", null, "PAID"),
                new AuditLogChangeDto("failureReason", null, "charge_disputed"));
    }

    @Test
    void shouldRecordRejectedLateChargeRefundWithGatewayErrorCode() {
        this.listener.handle(new LateChargeRefundRejected(snapshot(PaymentChannel.ONLINE, PaymentMethod.STRIPE,
                PaymentStatus.EXPIRED), "charge_disputed", NOW));

        final AuditLogEntryData entry = recordedEntry();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.PAYMENT);
        assertThat(entry.resourceId()).isEqualTo(new AuditLogResourceIdDto("1"));
        assertThat(entry.action()).isEqualTo("LATE_CHARGE_REFUND_REJECTED");
        assertThat(entry.changes()).contains(new AuditLogChangeDto("failureReason", null, "charge_disputed"));
        assertThat(entry.changes()).extracting(AuditLogChangeDto::currentValue).doesNotContain("17.22");
    }

    private AuditLogEntryData recordedEntry() {
        final ArgumentCaptor<AuditLogEntryIntegrationEvent> event =
                ArgumentCaptor.forClass(AuditLogEntryIntegrationEvent.class);
        verify(this.integrationEventPublisher).publish(event.capture());
        return event.getValue().payload();
    }

    private PaymentSnapshot snapshot(final PaymentChannel channel, final PaymentMethod method,
                                     final PaymentStatus status) {
        return new PaymentSnapshot(new PaymentId(1L), new PriceQuoteId(20L),
                Money.from(new BigDecimal("17.22"), Currency.PLN), channel, method, status, NOW, null);
    }
}
