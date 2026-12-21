package com.warehouse.handovertoken.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.application.port.secondary.HandoverTokenRepository;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.mapper.HandoverTokenPersistenceMapper;

public class HandoverTokenRepositoryImpl implements HandoverTokenRepository {

    private final HandoverTokenReadRepository repository;

    private final HandoverTokenPersistenceMapper mapper;

    public HandoverTokenRepositoryImpl(final HandoverTokenReadRepository repository,
                                       final HandoverTokenPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public boolean existsByRequestId(final HandoverTokenRequestId requestId) {
        return repository.existsByRequestId(requestId);
    }

    @Override
    public boolean existsRequestedAfter(final ShipmentId shipmentId, final OperatorId operatorId,
                                        final Instant requestedAt) {
        return repository.existsByShipmentIdAndOperatorIdAndRequestedAtAfter(shipmentId, operatorId, requestedAt);
    }

    @Override
    public Optional<HandoverToken> findLatestByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return repository.findFirstByShipmentIdAndOperatorIdOrderByRequestedAtDesc(shipmentId, operatorId)
                .map(mapper::toDomain);
    }

    @Override
    public void createOrUpdate(final HandoverToken handoverToken) {
        repository.saveAndFlush(mapper.toEntity(handoverToken));
    }
}
