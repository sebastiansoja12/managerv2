package com.warehouse.routetracker.application.port.secondary;

import java.util.Optional;

import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;

public interface RouteLogRepository {

    void createOrUpdate(final RouteLogRecord routeLogRecord);

    Optional<RouteLogRecord> findByShipmentId(final ShipmentId shipmentId);

    Optional<RouteLogRecord> findByShipmentId(final ShipmentId shipmentId, final TenantId tenantId);
}
