package com.warehouse.routetracker.domain.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.warehouse.routetracker.domain.enumeration.RouteLogFailureReason;
import com.warehouse.routetracker.domain.exception.RouteLogChangeNotAllowedException;
import com.warehouse.routetracker.domain.vo.RouteLogChange;
import com.warehouse.routetracker.domain.vo.RouteLogRecordDetail;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordDetailId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;

public class RouteLogRecord {

    private final RouteLogRecordId id;

    private final TenantId tenantId;

    private final RouteLogTarget target;

    private final List<RouteLogRecordDetail> routeLogRecordDetails;

    RouteLogRecord(final RouteLogRecordId id,
                   final TenantId tenantId,
                   final RouteLogTarget target,
                   final List<RouteLogRecordDetail> routeLogRecordDetails) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId is required");
        this.target = Objects.requireNonNull(target, "target is required");
        this.routeLogRecordDetails = new ArrayList<>(routeLogRecordDetails);
    }

    public static RouteLogRecord rehydrate(final RouteLogRecordId id,
                                           final TenantId tenantId,
                                           final RouteLogTarget target,
                                           final List<RouteLogRecordDetail> routeLogRecordDetails) {
        return new RouteLogRecord(id, tenantId, target, routeLogRecordDetails);
    }

    public void createEvent(final RouteLogChange change) {
        if (change.targetType() != target.type()) {
            throw new RouteLogChangeNotAllowedException(RouteLogFailureReason.CHANGE_NOT_ALLOWED);
        }
        if (!tenantId.equals(change.tenantId())) {
            throw new RouteLogChangeNotAllowedException(RouteLogFailureReason.CHANGE_OF_ANOTHER_TENANT);
        }
        if (routeLogRecordDetails.stream().anyMatch(detail -> detail.change().isSameAs(change))) {
            return;
        }
        routeLogRecordDetails.add(new RouteLogRecordDetail(RouteLogRecordDetailId.nextId(), change));
    }

    public RouteLogRecordSnapshot snapshot() {
        return new RouteLogRecordSnapshot(id, tenantId, target, routeLogRecordDetails.stream()
                .sorted(Comparator.comparing(detail -> detail.change().changedAt()))
                .toList());
    }
}
