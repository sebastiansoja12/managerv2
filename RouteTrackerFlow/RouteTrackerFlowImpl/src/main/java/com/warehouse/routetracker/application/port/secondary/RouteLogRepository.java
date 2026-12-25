package com.warehouse.routetracker.application.port.secondary;

import java.util.Optional;

import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;

public interface RouteLogRepository {

    void createOrUpdate(final RouteLogRecord routeLogRecord);

    Optional<RouteLogRecord> findByTarget(final RouteLogTarget target);

    Optional<RouteLogRecord> findByTarget(final RouteLogTarget target, final TenantId tenantId);
}
