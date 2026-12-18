package com.warehouse.deliverycollect.domain.vo;

public record PickupRequirements(boolean scanRequired, boolean skipInvalidShipments) {

    public static PickupRequirements none() {
        return new PickupRequirements(false, false);
    }
}
