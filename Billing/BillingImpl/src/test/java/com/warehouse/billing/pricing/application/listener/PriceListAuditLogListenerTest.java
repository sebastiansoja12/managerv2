package com.warehouse.billing.pricing.application.listener;

import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.billing.pricing.domain.event.PriceListReplaced;
import com.warehouse.billing.pricing.domain.vo.PriceListSnapshot;
import com.warehouse.billing.pricing.infrastructure.adapter.secondary.PriceListAuditLogServiceAdapter;
import com.warehouse.commonassets.identificator.PriceListId;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PriceListAuditLogListenerTest {

    private static final Instant NOW = Instant.parse("2026-11-24T12:00:00Z");

    private final IntegrationEventPublisher integrationEventPublisher = mock(IntegrationEventPublisher.class);

    private final PriceListAuditLogListener listener = new PriceListAuditLogListener(
            new PriceListAuditLogServiceAdapter(this.integrationEventPublisher));

    @Test
    void shouldRecordReplacedPriceListWithoutPrices() {
        this.listener.handle(new PriceListReplaced(new PriceListSnapshot(new PriceListId(3L), NOW), NOW));

        final ArgumentCaptor<AuditLogEntryIntegrationEvent> event =
                ArgumentCaptor.forClass(AuditLogEntryIntegrationEvent.class);
        verify(this.integrationEventPublisher).publish(event.capture());
        final AuditLogEntryData entry = event.getValue().payload();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.PRICE_LIST);
        assertThat(entry.resourceId()).isEqualTo(new AuditLogResourceIdDto("3"));
        assertThat(entry.action()).isEqualTo("REPLACED");
        assertThat(entry.changes()).isEmpty();
    }
}
