package com.warehouse.routetracker.domain.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.warehouse.routetracker.domain.vo.RouteLogEntry;
import com.warehouse.routetracker.domain.vo.RouteLogSnapshot;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogEntryId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public class RouteLog {

    private final RouteLogId id;

    private final ShipmentId shipmentId;

    private final List<RouteLogEntry> entries;

    RouteLog(final RouteLogId id, final ShipmentId shipmentId, final List<RouteLogEntry> entries) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.shipmentId = Objects.requireNonNull(shipmentId, "shipmentId is required");
        this.entries = new ArrayList<>(entries);
    }

    public static RouteLog rehydrate(final RouteLogId id,
                                     final ShipmentId shipmentId,
                                     final List<RouteLogEntry> entries) {
        return new RouteLog(id, shipmentId, entries);
    }

    public void record(final ShipmentChange change) {
        if (entries.stream().anyMatch(entry -> entry.change().isSameAs(change))) {
            return;
        }
        entries.add(new RouteLogEntry(RouteLogEntryId.nextId(), change));
    }

    public RouteLogSnapshot snapshot() {
        return new RouteLogSnapshot(id, shipmentId, entries.stream()
                .sorted(Comparator.comparing(entry -> entry.change().changedAt()))
                .toList());
    }
}
