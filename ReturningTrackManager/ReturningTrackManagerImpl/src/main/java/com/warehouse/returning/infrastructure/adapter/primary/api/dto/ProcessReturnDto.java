package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

public record ProcessReturnDto(ShipmentIdDto shipmentId, ShipmentIdDto returnShipmentId, ReturnIdDto returnId,
                               String processStatus, ReturnTokenApi returnToken) {

    @Override
    public String toString() {
        return "ProcessReturnDto[shipmentId=" + shipmentId + ", returnShipmentId=" + returnShipmentId
                + ", returnId=" + returnId + ", processStatus=" + processStatus + ", returnToken=******]";
    }
}
