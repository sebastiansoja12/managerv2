package com.warehouse.routetracker.domain.vo;

import java.util.List;

import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;

public record RouteLogRecordSnapshot(RouteLogRecordId id,
                                     TenantId tenantId,
                                     RouteLogTarget target,
                                     List<RouteLogRecordDetail> routeLogRecordDetails) {
}
