package com.warehouse.delivery.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.application.port.secondary.DeliveryHistoryRepository;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryHistoryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryHistoryEntityMapper;

public class DeliveryHistoryRepositoryImpl implements DeliveryHistoryRepository {

    private final TenantFilteredRepository<DeliveryHistoryEntity> repository;

    private final DeliveryHistoryEntityMapper mapper;

    public DeliveryHistoryRepositoryImpl(final TenantFilteredRepository<DeliveryHistoryEntity> repository,
                                         final DeliveryHistoryEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void save(final DeliveryHistoryEntry entry) {
        this.repository.create(this.mapper.toEntity(entry));
    }

    @Override
    public boolean exists(final DeliveryId deliveryId, final DeliveryHistoryEventType eventType,
                          final Instant occurredAt) {
        return this.repository.createCriteria(DeliveryHistoryEntity.class)
                .eq("deliveryId.id", deliveryId.getId())
                .eq("eventType", eventType)
                .eq("occurredAt", occurredAt)
                .count() > 0;
    }

    @Override
    public List<DeliveryHistoryEntry> findByDeliveryId(final DeliveryId deliveryId) {
        return this.repository.createCriteria(DeliveryHistoryEntity.class)
                .eq("deliveryId.id", deliveryId.getId())
                .desc("occurredAt")
                .list().stream()
                .map(this.mapper::toEntry)
                .toList();
    }
}
