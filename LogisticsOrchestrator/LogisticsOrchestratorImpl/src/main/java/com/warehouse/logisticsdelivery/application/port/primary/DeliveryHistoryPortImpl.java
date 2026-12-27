package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.logisticsdelivery.application.port.primary.command.CreateDeliveryHistoryEntryCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryHistoryRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class DeliveryHistoryPortImpl implements DeliveryHistoryPort {

    private final DeliveryHistoryRepository deliveryHistoryRepository;

    public DeliveryHistoryPortImpl(final DeliveryHistoryRepository deliveryHistoryRepository) {
        this.deliveryHistoryRepository = deliveryHistoryRepository;
    }

    @Override
    @Transactional
    public void create(final CreateDeliveryHistoryEntryCommand command) {
        if (this.deliveryHistoryRepository.exists(command.deliveryId(), command.eventType(), command.occurredAt())) {
            return;
        }
        this.deliveryHistoryRepository.save(new DeliveryHistoryEntry(command.deliveryId(), command.eventType(),
                command.occurredAt(), command.userId(), command.deliveryStatus(), command.status(),
                command.originDepartmentId(), command.destinationDepartmentId(), command.pickupMethod(),
                command.method(), command.pickupPointId(), command.deliveryPickupPointId(), command.supplierId(),
                command.vehicleId(), command.signatureRequired(), command.instructions(), command.plannedAt(),
                command.stepCount(), command.collectedBySupplierId(), command.collectedByVehicleId(),
                command.collectedAt()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryHistoryEntry> findHistory(final DeliveryId deliveryId) {
        return this.deliveryHistoryRepository.findByDeliveryId(deliveryId);
    }
}
