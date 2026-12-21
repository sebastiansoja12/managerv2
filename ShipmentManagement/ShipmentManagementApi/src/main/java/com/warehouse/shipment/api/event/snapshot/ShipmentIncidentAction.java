package com.warehouse.shipment.api.event.snapshot;

public enum ShipmentIncidentAction {
    MARK_LOST,
    RETURN_TO_SENDER,
    CANCEL,
    MARK_DELIVERED,
    REPACK,
    RESTORE
}
