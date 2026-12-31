package com.warehouse.delivery.application.listener;

import java.util.List;

import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.delivery.domain.enumeration.DeliveryAuditLogType;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import org.springframework.stereotype.Component;

@Component("delivery.deliveryAuditLogTranslator")
public class DeliveryAuditLogTranslator {

    @IntegrationEventTranslation
    public AuditLogEntryIntegrationEvent translate(final DeliveryChanged event) {
        return new AuditLogEntryIntegrationEvent(new AuditLogEntryData(
                AuditLogResourceTypeDto.DELIVERY,
                AuditLogResourceIdDto.of(event.getSnapshot().deliveryId().getId()),
                auditLogType(event).name(),
                List.of(),
                event.getTimestamp()));
    }

    private DeliveryAuditLogType auditLogType(final DeliveryChanged event) {
        return switch (event) {
            case final DeliveryCreated created -> DeliveryAuditLogType.CREATED;
            case final DeliveryAttemptRecorded attemptRecorded -> DeliveryAuditLogType.ATTEMPT_RECORDED;
            case final DeliveryCompleted completed -> DeliveryAuditLogType.COMPLETED;
            case final DeliveryCanceled canceled -> DeliveryAuditLogType.CANCELED;
            default -> DeliveryAuditLogType.MODIFIED;
        };
    }
}
