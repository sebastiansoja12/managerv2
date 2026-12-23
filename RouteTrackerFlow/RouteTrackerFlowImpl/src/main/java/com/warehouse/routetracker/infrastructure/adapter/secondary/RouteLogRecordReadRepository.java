package com.warehouse.routetracker.infrastructure.adapter.secondary;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.warehouse.routetracker.infrastructure.adapter.primary.api.ShipmentId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordEntity;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordId;

@Repository
public interface RouteLogRecordReadRepository extends JpaRepository<RouteLogRecordEntity, RouteLogRecordId> {

    @EntityGraph(attributePaths = "routeLogRecordDetails")
    @Query("SELECT r FROM RouteLogRecordEntity r WHERE r.shipmentId = :shipmentId")
    Optional<RouteLogRecordEntity> findByShipmentId(ShipmentId shipmentId);

    @Override
    @EntityGraph(attributePaths = "routeLogRecordDetails")
    List<RouteLogRecordEntity> findAll();

    @EntityGraph(attributePaths = "routeLogRecordDetails")
    @Query("""
            SELECT r FROM RouteLogRecordEntity r
            WHERE r.shipmentId = :shipmentId
              AND EXISTS (SELECT d.id FROM RouteLogRecordDetailEntity d
                          WHERE d.routeLogRecord = r AND d.tenantId.value = :tenantId)
            """)
    Optional<RouteLogRecordEntity> findByShipmentIdAndTenantId(ShipmentId shipmentId, Long tenantId);

    @EntityGraph(attributePaths = "routeLogRecordDetails")
    @Query("""
            SELECT r FROM RouteLogRecordEntity r
            WHERE EXISTS (SELECT d.id FROM RouteLogRecordDetailEntity d
                          WHERE d.routeLogRecord = r AND d.tenantId.value = :tenantId)
            """)
    List<RouteLogRecordEntity> findAllByTenantId(Long tenantId);
}
