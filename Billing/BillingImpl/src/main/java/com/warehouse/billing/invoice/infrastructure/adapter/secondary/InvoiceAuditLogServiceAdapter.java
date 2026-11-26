package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuditLogServicePort;
import com.warehouse.billing.invoice.domain.vo.InvoiceAuditLog;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;

import java.time.Instant;

public class InvoiceAuditLogServiceAdapter implements InvoiceAuditLogServicePort {

    private final IntegrationEventPublisher integrationEventPublisher;

    public InvoiceAuditLogServiceAdapter(final IntegrationEventPublisher integrationEventPublisher) {
        this.integrationEventPublisher = integrationEventPublisher;
    }

    @Override
    public void record(final InvoiceAuditLog invoiceAuditLog) {
        this.integrationEventPublisher.publish(new AuditLogEntryIntegrationEvent(new AuditLogEntryData(
                AuditLogResourceTypeDto.INVOICE,
                AuditLogResourceIdDto.of(invoiceAuditLog.invoiceId().value()),
                invoiceAuditLog.type().name(),
                invoiceAuditLog.changes().stream()
                        .map(change -> new AuditLogChangeDto(change.field(), change.previousValue(),
                                change.currentValue()))
                        .toList(),
                Instant.now())));
    }
}
