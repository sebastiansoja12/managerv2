package com.warehouse.routetracker.application.port.secondary;

import java.util.Optional;

import com.warehouse.routetracker.domain.model.RouteLog;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;

public interface RouteLogRepository {

    void createOrUpdate(final RouteLog routeLog);

    Optional<RouteLog> findByShipmentId(final ShipmentId shipmentId);

    Optional<RouteLog> findByShipmentId(final ShipmentId shipmentId, final TenantId tenantId);
}
