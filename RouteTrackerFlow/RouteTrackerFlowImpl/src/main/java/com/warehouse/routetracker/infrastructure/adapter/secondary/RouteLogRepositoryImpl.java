package com.warehouse.routetracker.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.mapper.RouteLogPersistenceMapper;

public class RouteLogRepositoryImpl implements RouteLogRepository {

    private final RouteLogRecordReadRepository routeLogRecordReadRepository;

    private final RouteLogPersistenceMapper persistenceMapper;

    public RouteLogRepositoryImpl(final RouteLogRecordReadRepository routeLogRecordReadRepository,
                                  final RouteLogPersistenceMapper persistenceMapper) {
        this.routeLogRecordReadRepository = routeLogRecordReadRepository;
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public void createOrUpdate(final RouteLogRecord routeLogRecord) {
        this.routeLogRecordReadRepository.save(this.persistenceMapper.toEntity(routeLogRecord));
    }

    @Override
    public Optional<RouteLogRecord> findByShipmentId(final ShipmentId shipmentId) {
        return this.routeLogRecordReadRepository
                .findByShipmentId(new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.ShipmentId(shipmentId.value()))
                .map(this.persistenceMapper::toDomain);
    }

    @Override
    public Optional<RouteLogRecord> findByShipmentId(final ShipmentId shipmentId, final TenantId tenantId) {
        return this.routeLogRecordReadRepository
                .findByShipmentIdAndTenantId(
                        new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.ShipmentId(shipmentId.value()),
                        new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId(tenantId.value()))
                .map(this.persistenceMapper::toDomain);
    }
}
