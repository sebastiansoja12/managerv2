package com.warehouse.billing.pricing.infrastructure.adapter.secondary;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.billing.pricing.application.port.secondary.PriceListAuditLogServicePort;
import com.warehouse.billing.pricing.domain.vo.PriceListAuditLog;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;

import java.time.Instant;

public class PriceListAuditLogServiceAdapter implements PriceListAuditLogServicePort {

    private final IntegrationEventPublisher integrationEventPublisher;

    public PriceListAuditLogServiceAdapter(final IntegrationEventPublisher integrationEventPublisher) {
        this.integrationEventPublisher = integrationEventPublisher;
    }

    @Override
    public void record(final PriceListAuditLog priceListAuditLog) {
        this.integrationEventPublisher.publish(new AuditLogEntryIntegrationEvent(new AuditLogEntryData(
                AuditLogResourceTypeDto.PRICE_LIST,
                AuditLogResourceIdDto.of(priceListAuditLog.priceListId().value()),
                priceListAuditLog.type().name(),
                priceListAuditLog.changes().stream()
                        .map(change -> new AuditLogChangeDto(change.field(), change.previousValue(),
                                change.currentValue()))
                        .toList(),
                Instant.now())));
    }
}
