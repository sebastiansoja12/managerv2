package com.warehouse.routetracker.infrastructure.adapter.secondary;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogEntity;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.ShipmentId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId;

public interface RouteLogReadRepository extends JpaRepository<RouteLogEntity, RouteLogId> {

    @EntityGraph(attributePaths = "entries")
    Optional<RouteLogEntity> findByShipmentId(final ShipmentId shipmentId);

    @EntityGraph(attributePaths = "entries")
    @Query("""
            SELECT r FROM RouteLogEntity r
            WHERE r.shipmentId = :shipmentId
              AND EXISTS (SELECT e.id FROM RouteLogEntryEntity e
                          WHERE e.routeLogId = r.id AND e.tenantId = :tenantId)
            """)
    Optional<RouteLogEntity> findByShipmentIdAndTenantId(final ShipmentId shipmentId, final TenantId tenantId);
}
