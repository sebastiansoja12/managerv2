package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.commonassets.repository.NoOperatorContextRepository;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.shipment.application.port.secondary.ShipmentRepository;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.ShipmentOwnerContext;
import com.warehouse.shipment.infrastructure.adapter.secondary.entity.ShipmentEntity;
import com.warehouse.shipment.infrastructure.adapter.secondary.exception.ShipmentNotFoundException;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.ShipmentPersistenceMapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ShipmentRepositoryImpl implements ShipmentRepository {

    private final OperatorFilteredRepository<ShipmentEntity> writeRepository;
    private final NoOperatorContextRepository<ShipmentEntity> noOperatorContextRepository;
    private final ShipmentPersistenceMapper persistenceMapper;

    public ShipmentRepositoryImpl(final OperatorFilteredRepository<ShipmentEntity> writeRepository,
                                  final NoOperatorContextRepository<ShipmentEntity> noOperatorContextRepository,
                                  final ShipmentPersistenceMapper persistenceMapper) {
        this.writeRepository = writeRepository;
        this.noOperatorContextRepository = noOperatorContextRepository;
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public void createOrUpdate(final Shipment shipment) {
        final ShipmentEntity entity = this.persistenceMapper.toEntity(shipment);
        if (shipmentExists(shipment.getShipmentId())) {
            shipment.applyPersistedVersion(writeRepository.updateAndFlush(entity).getVersion());
        } else {
            writeRepository.create(entity);
            shipment.applyPersistedVersion(entity.getVersion());
        }
    }

    @Override
    public List<Shipment> findAllByIds(final Collection<ShipmentId> shipmentIds) {
        if (shipmentIds.isEmpty()) {
            return List.of();
        }
        return writeRepository.createCriteria(ShipmentEntity.class)
                .in("shipmentId.value", shipmentIds.stream().map(ShipmentId::getValue).toList())
                .list()
                .stream()
                .map(this.persistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        if (shipmentIds.isEmpty()) {
            return Map.of();
        }
        return writeRepository.createCriteria(ShipmentEntity.class)
                .in("shipmentId.value", shipmentIds.stream().map(ShipmentId::getValue).toList())
                .list()
                .stream()
                .collect(Collectors.toMap(ShipmentEntity::getShipmentId, ShipmentEntity::getTrackingNumber));
    }

    @Override
    public List<Shipment> findAllByTrackingNumbers(final Collection<TrackingNumber> trackingNumbers) {
        if (trackingNumbers.isEmpty()) {
            return List.of();
        }
        return writeRepository.createCriteria(ShipmentEntity.class)
                .in("trackingNumber.value", trackingNumbers.stream().map(TrackingNumber::value).toList())
                .list()
                .stream()
                .map(this.persistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Shipment findById(final ShipmentId shipmentId) {
        return writeRepository.createCriteria(ShipmentEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .map(this.persistenceMapper::toDomain)
                .orElseThrow(() -> new ShipmentNotFoundException("Shipment was not found"));
    }

    @Override
    public boolean exists(final ShipmentId shipmentId) {
        return shipmentId != null && writeRepository.createCriteria(ShipmentEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .isPresent();
    }

    @Override
    public Optional<Shipment> findByExternalId(final ExternalId<String> externalId) {
        return writeRepository.createCriteria(ShipmentEntity.class)
                .eq("externalId.value", externalId.value())
                .one()
                .map(this.persistenceMapper::toDomain);
    }

    @Override
    public Optional<ShipmentId> findIdByExternalId(final ExternalId<String> externalId) {
        return writeRepository.createCriteria(ShipmentEntity.class)
                .eq("externalId.value", externalId.value())
                .one()
                .map(ShipmentEntity::getShipmentId);
    }

    @Override
    public Optional<Shipment> findSourceShipment(final Shipment derivedShipment) {
        return writeRepository.createCriteria(ShipmentEntity.class)
                .eq("shipmentRelatedId.value", derivedShipment.getShipmentId().getValue())
                .lt("createdAt", derivedShipment.getCreatedAt())
                .maxResults(1)
                .one()
                .map(this.persistenceMapper::toDomain);
    }

    @Override
    public Shipment findByTrackingNumber(final TrackingNumber trackingNumber) {
        return writeRepository.createCriteria(ShipmentEntity.class)
                .eq("trackingNumber.value", trackingNumber.value())
                .one()
                .map(this.persistenceMapper::toDomain)
                .orElseThrow(() -> new ShipmentNotFoundException("Shipment was not found"));
    }

    @Override
    public Optional<Shipment> findByPriceQuoteId(final PriceQuoteId priceQuoteId) {
        return writeRepository.createCriteria(ShipmentEntity.class)
                .eq("priceQuoteId.value", priceQuoteId.value())
                .one()
                .map(this.persistenceMapper::toDomain);
    }

    @Override
    public Optional<OperatorId> findOperatorIdByTrackingNumber(final TrackingNumber trackingNumber) {
        return noOperatorContextRepository.createCriteria(ShipmentEntity.class)
                .eq("trackingNumber.value", trackingNumber.value())
                .one()
                .map(ShipmentEntity::operatorId);
    }

    @Override
    public List<Shipment> findAll() {
        return this.writeRepository.createCriteria(ShipmentEntity.class)
                .list()
                .stream()
                .map(this.persistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Shipment> findAllCreatedBetween(final LocalDateTime createdFromInclusive,
                                                final LocalDateTime createdToExclusive) {
        return this.writeRepository.createCriteria(ShipmentEntity.class)
                .ge("createdAt", createdFromInclusive)
                .lt("createdAt", createdToExclusive)
                .list()
                .stream()
                .map(this.persistenceMapper::toDomain)
                .toList();
    }

    private boolean shipmentExists(final ShipmentId shipmentId) {
        return shipmentId != null && this.writeRepository.createCriteria(ShipmentEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .isPresent();
    }

    @Override
    public boolean existsAny() {
        return !writeRepository.createCriteria(ShipmentEntity.class)
                .maxResults(1)
                .list()
                .isEmpty();
    }

    @Override
    public ShipmentOwnerContext findContext(final TrackingNumber trackingNumber) {
        return noOperatorContextRepository.createCriteria(ShipmentEntity.class)
                .eq("trackingNumber.value", trackingNumber.value())
                .one()
                .map(shipment -> new ShipmentOwnerContext(shipment.operatorId()))
                .orElseThrow(() -> new ShipmentNotFoundException("Shipment: " + trackingNumber.value() + " was not found"));
    }
}
