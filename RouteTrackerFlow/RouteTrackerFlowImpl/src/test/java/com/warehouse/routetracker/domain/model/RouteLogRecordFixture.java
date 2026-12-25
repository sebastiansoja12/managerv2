package com.warehouse.routetracker.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.vo.PalletChange;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.PalletId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public final class RouteLogRecordFixture {

    public static final ShipmentId SHIPMENT_ID = new ShipmentId(345678L);
    public static final RouteLogTarget TARGET = RouteLogTarget.shipment(SHIPMENT_ID);
    public static final RouteLogTarget PALLET_TARGET = RouteLogTarget.pallet(new PalletId("5e1c0c0a-7f0f-4c0e-9d42-1f6f0f1f2a11"));
    public static final TenantId TENANT_ID = new TenantId(3L);
    public static final LocalDateTime CHANGED_AT = LocalDateTime.of(2026, 12, 25, 12, 0);

    private RouteLogRecordFixture() {
    }

    public static RouteLogRecord routeLogRecord() {
        return new RouteLogRecordFactory().open(TENANT_ID, TARGET);
    }

    public static RouteLogRecord palletRouteLogRecord() {
        return new RouteLogRecordFactory().open(TENANT_ID, PALLET_TARGET);
    }

    public static PalletChange palletChange(final PalletStatus palletStatus, final LocalDateTime changedAt) {
        return new PalletChange(new EventId(UUID.randomUUID()), "pallet.status-changed", palletStatus, changedAt,
                TENANT_ID, new DepartmentId(30L), new UserId(4L), "details");
    }

    public static ShipmentChange change(final ShipmentStatus shipmentStatus, final LocalDateTime changedAt) {
        return change(new EventId(UUID.randomUUID()), shipmentStatus, changedAt);
    }

    public static ShipmentChange change(final EventId eventId,
                                        final ShipmentStatus shipmentStatus,
                                        final LocalDateTime changedAt) {
        return new ShipmentChange(eventId, "shipment.status.changed", shipmentStatus, changedAt, TENANT_ID,
                new DepartmentId(30L), new UserId(4L));
    }
}
