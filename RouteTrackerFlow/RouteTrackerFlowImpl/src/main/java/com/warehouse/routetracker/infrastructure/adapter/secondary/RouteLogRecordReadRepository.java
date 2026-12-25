package com.warehouse.routetracker.infrastructure.adapter.secondary;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordEntity;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.RouteLogTargetType;

public interface RouteLogRecordReadRepository extends JpaRepository<RouteLogRecordEntity, RouteLogRecordId> {

    @EntityGraph(attributePaths = "routeLogRecordDetails")
    Optional<RouteLogRecordEntity> findByTargetTypeAndTargetId(final RouteLogTargetType targetType, final String targetId);

    @EntityGraph(attributePaths = "routeLogRecordDetails")
    @Query("""
            SELECT r FROM RouteLogRecordEntity r
            WHERE r.targetType = :targetType
              AND r.targetId = :targetId
              AND EXISTS (SELECT d.id FROM RouteLogRecordDetailEntity d
                          WHERE d.routeLogRecordId = r.id AND d.tenantId = :tenantId)
            """)
    Optional<RouteLogRecordEntity> findByTargetAndTenantId(final RouteLogTargetType targetType,
                                                           final String targetId,
                                                           final TenantId tenantId);
}
