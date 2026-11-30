package com.warehouse.billing.payment.infrastructure.adapter.secondary;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.billing.payment.application.port.secondary.PaymentAuditLogServicePort;
import com.warehouse.billing.payment.domain.vo.PaymentAuditLog;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;

import java.time.Instant;

public class PaymentAuditLogServiceAdapter implements PaymentAuditLogServicePort {

    private final IntegrationEventPublisher integrationEventPublisher;

    public PaymentAuditLogServiceAdapter(final IntegrationEventPublisher integrationEventPublisher) {
        this.integrationEventPublisher = integrationEventPublisher;
    }

    @Override
    public void record(final PaymentAuditLog paymentAuditLog) {
        this.integrationEventPublisher.publish(new AuditLogEntryIntegrationEvent(new AuditLogEntryData(
                AuditLogResourceTypeDto.PAYMENT,
                AuditLogResourceIdDto.of(paymentAuditLog.paymentId().value()),
                paymentAuditLog.type().name(),
                paymentAuditLog.changes().stream()
                        .map(change -> new AuditLogChangeDto(change.field(), change.previousValue(),
                                change.currentValue()))
                        .toList(),
                Instant.now())));
    }
}
