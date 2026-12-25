package com.warehouse.routetracker.domain.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.warehouse.routetracker.domain.vo.RouteLogRecordDetail;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordDetailId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public class RouteLogRecord {

    private final RouteLogRecordId id;

    private final ShipmentId shipmentId;

    private final List<RouteLogRecordDetail> routeLogRecordDetails;

    RouteLogRecord(final RouteLogRecordId id,
                   final ShipmentId shipmentId,
                   final List<RouteLogRecordDetail> routeLogRecordDetails) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.shipmentId = Objects.requireNonNull(shipmentId, "shipmentId is required");
        this.routeLogRecordDetails = new ArrayList<>(routeLogRecordDetails);
    }

    public static RouteLogRecord rehydrate(final RouteLogRecordId id,
                                           final ShipmentId shipmentId,
                                           final List<RouteLogRecordDetail> routeLogRecordDetails) {
        return new RouteLogRecord(id, shipmentId, routeLogRecordDetails);
    }

    public void createShipmentEvent(final ShipmentChange change) {
        if (routeLogRecordDetails.stream().anyMatch(detail -> detail.change().isSameAs(change))) {
            return;
        }
        routeLogRecordDetails.add(new RouteLogRecordDetail(RouteLogRecordDetailId.nextId(), change));
    }

    public RouteLogRecordSnapshot snapshot() {
        return new RouteLogRecordSnapshot(id, shipmentId, routeLogRecordDetails.stream()
                .sorted(Comparator.comparing(detail -> detail.change().changedAt()))
                .toList());
    }
}
