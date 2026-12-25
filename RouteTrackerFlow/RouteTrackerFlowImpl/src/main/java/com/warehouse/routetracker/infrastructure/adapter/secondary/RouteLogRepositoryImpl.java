package com.warehouse.routetracker.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.model.RouteLog;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.mapper.RouteLogPersistenceMapper;

public class RouteLogRepositoryImpl implements RouteLogRepository {

    private final RouteLogReadRepository routeLogReadRepository;

    private final RouteLogPersistenceMapper persistenceMapper;

    public RouteLogRepositoryImpl(final RouteLogReadRepository routeLogReadRepository,
                                  final RouteLogPersistenceMapper persistenceMapper) {
        this.routeLogReadRepository = routeLogReadRepository;
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public void createOrUpdate(final RouteLog routeLog) {
        this.routeLogReadRepository.save(this.persistenceMapper.toEntity(routeLog));
    }

    @Override
    public Optional<RouteLog> findByShipmentId(final ShipmentId shipmentId) {
        return this.routeLogReadRepository
                .findByShipmentId(new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.ShipmentId(shipmentId.value()))
                .map(this.persistenceMapper::toDomain);
    }

    @Override
    public Optional<RouteLog> findByShipmentId(final ShipmentId shipmentId, final TenantId tenantId) {
        return this.routeLogReadRepository
                .findByShipmentIdAndTenantId(
                        new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.ShipmentId(shipmentId.value()),
                        new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId(tenantId.value()))
                .map(this.persistenceMapper::toDomain);
    }
}
