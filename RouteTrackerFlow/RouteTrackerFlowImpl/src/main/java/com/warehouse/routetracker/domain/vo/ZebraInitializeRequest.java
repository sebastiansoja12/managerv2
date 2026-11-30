package com.warehouse.routetracker.domain.vo;

import java.util.Objects;

import com.warehouse.routetracker.domain.enumeration.ProcessType;

public final class ZebraInitializeRequest {
    private final Long shipmentId;
    private final ProcessType processType;

    public ZebraInitializeRequest(final Long shipmentId, final ProcessType processType) {
        this.shipmentId = shipmentId;
        this.processType = processType;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ZebraInitializeRequest other)) {
            return false;
        }
        return Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(processType, other.processType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shipmentId, processType);
    }

    @Override
    public String toString() {
        return "ZebraInitializeRequest(shipmentId=" + shipmentId
                + ", processType=" + processType + ")";
    }
}
