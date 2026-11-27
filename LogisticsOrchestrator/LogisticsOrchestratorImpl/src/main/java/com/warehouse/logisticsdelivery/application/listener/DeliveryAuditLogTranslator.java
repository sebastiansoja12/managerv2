package com.warehouse.logisticsdelivery.application.listener;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.commonassets.helper.SnapshotDifference;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryAuditLogType;
import com.warehouse.logisticsdelivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.logisticsdelivery.domain.event.DeliveryCanceled;
import com.warehouse.logisticsdelivery.domain.event.DeliveryChanged;
import com.warehouse.logisticsdelivery.domain.event.DeliveryCompleted;
import com.warehouse.logisticsdelivery.domain.event.DeliveryCreated;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DeliveryAuditLogTranslator {

    private static final Set<String> IGNORED_FIELDS = Set.of("deliveryId", "target", "shipmentId", "type",
            "createdAt", "token", "deliverySteps");

    @IntegrationEventTranslation
    public AuditLogEntryIntegrationEvent translate(final DeliveryChanged event) {
        final DeliverySnapshot snapshot = event.getSnapshot();
        return new AuditLogEntryIntegrationEvent(new AuditLogEntryData(
                AuditLogResourceTypeDto.DELIVERY,
                AuditLogResourceIdDto.of(snapshot.deliveryId().getId()),
                auditLogType(event).name(),
                SnapshotDifference.of(snapshot, IGNORED_FIELDS).stream()
                        .map(change -> new AuditLogChangeDto(change.field(), change.previousValue(),
                                change.currentValue()))
                        .toList(),
                event.getTimestamp()));
    }

    private DeliveryAuditLogType auditLogType(final DeliveryChanged event) {
        return switch (event) {
            case final DeliveryCreated ignored -> DeliveryAuditLogType.CREATED;
            case final DeliveryAttemptRecorded ignored -> DeliveryAuditLogType.ATTEMPT_RECORDED;
            case final DeliveryCompleted ignored -> DeliveryAuditLogType.COMPLETED;
            case final DeliveryCanceled ignored -> DeliveryAuditLogType.CANCELED;
            default -> DeliveryAuditLogType.MODIFIED;
        };
    }
}
