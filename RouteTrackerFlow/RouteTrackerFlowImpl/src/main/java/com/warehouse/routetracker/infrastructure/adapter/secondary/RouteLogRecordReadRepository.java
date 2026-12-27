package com.warehouse.routetracker.infrastructure.adapter.secondary;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordEntity;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.RouteLogTargetType;

public interface RouteLogRecordReadRepository extends JpaRepository<RouteLogRecordEntity, RouteLogRecordId> {

    @EntityGraph(attributePaths = "routeLogRecordDetails")
    Optional<RouteLogRecordEntity> findByTenantIdAndTargetTypeAndTargetId(final TenantId tenantId,
                                                                          final RouteLogTargetType targetType,
                                                                          final String targetId);
}
