package com.warehouse.delivery.application.port.primary;

import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.application.port.secondary.DeliveryHistoryRepository;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import org.springframework.transaction.annotation.Transactional;

public class DeliveryHistoryPortImpl implements DeliveryHistoryPort {

    private final DeliveryHistoryRepository deliveryHistoryRepository;

    private final TenantContextProvider tenantContextProvider;

    public DeliveryHistoryPortImpl(final DeliveryHistoryRepository deliveryHistoryRepository,
                                   final TenantContextProvider tenantContextProvider) {
        this.deliveryHistoryRepository = deliveryHistoryRepository;
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    @Transactional
    public void record(final DeliveryChanged event) {
        final DeliveryHistoryEventType eventType = switch (event) {
            case final DeliveryCreated created -> DeliveryHistoryEventType.CREATED;
            case final DeliveryAttemptRecorded attemptRecorded -> DeliveryHistoryEventType.ATTEMPT_RECORDED;
            case final DeliveryCompleted completed -> DeliveryHistoryEventType.COMPLETED;
            case final DeliveryCanceled canceled -> DeliveryHistoryEventType.CANCELED;
            default -> DeliveryHistoryEventType.MODIFIED;
        };
        this.deliveryHistoryRepository.save(eventType, event.getSnapshot(),
                this.tenantContextProvider.currentContext().map(TenantDetails::userId).orElse(null),
                event.getTimestamp());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryHistoryEntry> findHistory(final DeliveryId deliveryId) {
        return this.deliveryHistoryRepository.findByDeliveryId(deliveryId);
    }
}
