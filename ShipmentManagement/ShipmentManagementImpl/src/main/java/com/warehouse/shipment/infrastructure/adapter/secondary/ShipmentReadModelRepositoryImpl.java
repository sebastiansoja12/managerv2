package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.shipment.domain.vo.ShipmentDeliveryDetails;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.PalletTrackingNumber;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.shipment.application.port.secondary.ShipmentReadModelRepository;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;
import com.warehouse.shipment.infrastructure.adapter.secondary.entity.ShipmentReadEntity;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.ShipmentPersistenceMapper;

public class ShipmentReadModelRepositoryImpl implements ShipmentReadModelRepository {

    private final OperatorFilteredRepository<ShipmentReadEntity> repository;
    private final ShipmentPersistenceMapper persistenceMapper;

    public ShipmentReadModelRepositoryImpl(final OperatorFilteredRepository<ShipmentReadEntity> repository,
                                           final ShipmentPersistenceMapper persistenceMapper) {
        this.repository = repository;
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public void sync(final ShipmentSnapshot snapshot) {
        final Optional<ShipmentReadEntity> currentEntity = currentEntity(snapshot);
        save(snapshot, currentEntity, currentEntity.map(this.persistenceMapper::deliveryDetails)
                .orElse(ShipmentDeliveryDetails.NONE));
    }

    @Override
    public void sync(final ShipmentSnapshot snapshot, final ShipmentDeliveryDetails deliveryDetails) {
        save(snapshot, currentEntity(snapshot), deliveryDetails);
    }

    private Optional<ShipmentReadEntity> currentEntity(final ShipmentSnapshot snapshot) {
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("shipmentId.value", snapshot.shipmentId().getValue())
                .one();
    }

    private void save(final ShipmentSnapshot snapshot, final Optional<ShipmentReadEntity> currentEntity,
                      final ShipmentDeliveryDetails deliveryDetails) {
        final ShipmentReadEntity entity = this.persistenceMapper.withPalletTrackingNumber(
                this.persistenceMapper.withIncidentReported(
                        this.persistenceMapper.withDeliveryDetails(this.persistenceMapper.toReadEntity(snapshot),
                                deliveryDetails),
                        currentEntity.map(this.persistenceMapper::incidentReported).orElse(false)),
                currentEntity.map(this.persistenceMapper::palletTrackingNumber).orElse(null));
        if (currentEntity.isPresent()) {
            this.repository.update(entity);
        } else {
            this.repository.create(entity);
        }
    }

    @Override
    public void changeIncidentReported(final ShipmentId shipmentId, final boolean incidentReported) {
        this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .ifPresent(entity -> this.repository.update(
                        this.persistenceMapper.withIncidentReported(entity, incidentReported)));
    }

    @Override
    public Optional<Shipment> findById(final ShipmentId shipmentId) {
        if (shipmentId == null) {
            return Optional.empty();
        }
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .map(this::toDomain);
    }

    @Override
    public Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        if (shipmentIds.isEmpty()) {
            return Map.of();
        }
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .in("shipmentId.value", shipmentIds.stream().map(ShipmentId::getValue).toList())
                .list()
                .stream()
                .collect(Collectors.toMap(ShipmentReadEntity::getShipmentId, ShipmentReadEntity::getTrackingNumber,
                        (first, second) -> first));
    }

    @Override
    public Optional<ShipmentDeliveryDetails> findDeliveryDetails(final ShipmentId shipmentId) {
        if (shipmentId == null) {
            return Optional.empty();
        }
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .map(this.persistenceMapper::deliveryDetails);
    }

    @Override
    public boolean isIncidentReported(final ShipmentId shipmentId) {
        return shipmentId != null && this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .map(this.persistenceMapper::incidentReported)
                .orElse(false);
    }

    @Override
    public void changePalletTrackingNumber(final ShipmentId shipmentId,
                                           final PalletTrackingNumber palletTrackingNumber) {
        this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .ifPresent(entity -> this.repository.update(
                        this.persistenceMapper.withPalletTrackingNumber(entity, palletTrackingNumber)));
    }

    @Override
    public Optional<PalletTrackingNumber> findPalletTrackingNumber(final ShipmentId shipmentId) {
        if (shipmentId == null) {
            return Optional.empty();
        }
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .map(this.persistenceMapper::palletTrackingNumber);
    }

    @Override
    public boolean exists(final ShipmentId shipmentId) {
        return shipmentId != null && this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .one()
                .isPresent();
    }

    @Override
    public Optional<Shipment> findByExternalId(final ExternalId<String> externalId) {
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("externalId.value", externalId.value())
                .one()
                .map(this::toDomain);
    }

    @Override
    public Optional<ShipmentId> findIdByExternalId(final ExternalId<String> externalId) {
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("externalId.value", externalId.value())
                .one()
                .map(ShipmentReadEntity::getShipmentId);
    }

    @Override
    public Optional<Shipment> findByTrackingNumber(final TrackingNumber trackingNumber) {
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("trackingNumber.value", trackingNumber.value())
                .one()
                .map(this::toDomain);
    }

    private Shipment toDomain(final ShipmentReadEntity entity) {
        return persistenceMapper.toDomain(entity);
    }

    @Override
    public long countCreatedForDestinationBetween(final DepartmentId departmentId,
                                                  final LocalDateTime createdFromInclusive,
                                                  final LocalDateTime createdToExclusive) {
        return this.repository.createCriteria(ShipmentReadEntity.class)
                .eq("destinationDepartmentId.value", departmentId.getValue())
                .ge("createdAt", createdFromInclusive)
                .lt("createdAt", createdToExclusive)
                .ne("shipmentStatus", ShipmentStatus.CANCELED)
                .count();
    }
}
