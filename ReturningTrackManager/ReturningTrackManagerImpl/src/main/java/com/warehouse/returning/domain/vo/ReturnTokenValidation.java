package com.warehouse.returning.domain.vo;

public record ReturnTokenValidation(ShipmentId shipmentId, boolean valid, String message, String faultDescription) {

    public static ReturnTokenValidation valid(final ShipmentId shipmentId) {
        return new ReturnTokenValidation(shipmentId, true, "Return token is valid", null);
    }

    public static ReturnTokenValidation invalid(final ShipmentId shipmentId, final String faultDescription) {
        return new ReturnTokenValidation(shipmentId, false, "Wrong return token", faultDescription);
    }
}
