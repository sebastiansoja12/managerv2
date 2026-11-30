package com.warehouse.billing.customer.infrastructure.adapter.secondary;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.billing.customer.application.port.secondary.BillingCustomerAuditLogServicePort;
import com.warehouse.billing.customer.domain.vo.BillingCustomerAuditLog;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;

import java.time.Instant;

public class BillingCustomerAuditLogServiceAdapter implements BillingCustomerAuditLogServicePort {

    private final IntegrationEventPublisher integrationEventPublisher;

    public BillingCustomerAuditLogServiceAdapter(final IntegrationEventPublisher integrationEventPublisher) {
        this.integrationEventPublisher = integrationEventPublisher;
    }

    @Override
    public void record(final BillingCustomerAuditLog billingCustomerAuditLog) {
        this.integrationEventPublisher.publish(new AuditLogEntryIntegrationEvent(new AuditLogEntryData(
                AuditLogResourceTypeDto.BILLING_CUSTOMER,
                AuditLogResourceIdDto.of(billingCustomerAuditLog.billingCustomerId().value()),
                billingCustomerAuditLog.type().name(),
                billingCustomerAuditLog.changes().stream()
                        .map(change -> new AuditLogChangeDto(change.field(), change.previousValue(),
                                change.currentValue()))
                        .toList(),
                Instant.now())));
    }
}
