package com.warehouse.routetracker.domain.vo;

import com.warehouse.routetracker.domain.enumeration.ProcessType;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordDetailId;

public record RouteLogRecordDetail(RouteLogRecordDetailId id, ShipmentChange change) {

    public ProcessType processType() {
        return switch (change.shipmentStatus()) {
            case PLANNED, CREATED, PREPARED, ACCEPTED -> ProcessType.CREATED;
            case REROUTE -> ProcessType.REROUTE;
            case COLLECTED, SENT, OUT_FOR_DELIVERY, HANDOVER, DELIVERY, LOST -> ProcessType.ROUTE;
            case UNDELIVERABLE -> ProcessType.MISS;
            case RETURN -> ProcessType.RETURN;
            case REDIRECT -> ProcessType.REDIRECT;
            case CANCELED -> ProcessType.CANCELED;
        };
    }
}
