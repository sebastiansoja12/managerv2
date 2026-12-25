package com.warehouse.routetracker.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.RouteLogTargetType;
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
    public Optional<RouteLogRecord> findByTarget(final RouteLogTarget target) {
        return this.routeLogRecordReadRepository
                .findByTargetTypeAndTargetId(RouteLogTargetType.valueOf(target.type().name()), target.id())
                .map(this.persistenceMapper::toDomain);
    }

    @Override
    public Optional<RouteLogRecord> findByTarget(final RouteLogTarget target, final TenantId tenantId) {
        return this.routeLogRecordReadRepository
                .findByTargetAndTenantId(
                        RouteLogTargetType.valueOf(target.type().name()),
                        target.id(),
                        new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId(tenantId.value()))
                .map(this.persistenceMapper::toDomain);
    }
}
