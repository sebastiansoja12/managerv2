package com.warehouse.delivery.application.port.primary;

import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.application.port.secondary.DeliveryHistoryRepository;
import com.warehouse.delivery.application.service.DeliveryFinder;
import org.springframework.transaction.annotation.Transactional;

public class DeliveryHistoryPortImpl implements DeliveryHistoryPort {

    private final DeliveryFinder deliveryFinder;

    private final DeliveryHistoryRepository deliveryHistoryRepository;

    public DeliveryHistoryPortImpl(final DeliveryFinder deliveryFinder,
                                   final DeliveryHistoryRepository deliveryHistoryRepository) {
        this.deliveryFinder = deliveryFinder;
        this.deliveryHistoryRepository = deliveryHistoryRepository;
    }

    @Override
    @Transactional
    public void record(final DeliveryHistoryEntry entry) {
        if (!this.deliveryHistoryRepository.exists(entry.deliveryId(), entry.eventType(), entry.occurredAt())) {
            this.deliveryHistoryRepository.save(entry);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryHistoryEntry> findHistory(final DeliveryId deliveryId) {
        return this.deliveryHistoryRepository.findByDeliveryId(
                this.deliveryFinder.get(deliveryId).deliveryId());
    }
}
