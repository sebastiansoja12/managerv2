package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;

public class ReturnPackageResponse {
    private final ShipmentId shipmentId;
    private final ReturnToken returnToken;

    public ReturnPackageResponse(final ShipmentId shipmentId, final ReturnToken returnToken) {
        this.shipmentId = shipmentId;
        this.returnToken = returnToken;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public ReturnToken getReturnToken() {
        return returnToken;
    }

    public static ReturnPackageResponseBuilder builder() {
        return new ReturnPackageResponseBuilder();
    }

    public static class ReturnPackageResponseBuilder {

        private ShipmentId shipmentId;
        private ReturnToken returnToken;

        ReturnPackageResponseBuilder() {
        }

        public ReturnPackageResponseBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ReturnPackageResponseBuilder returnToken(final ReturnToken returnToken) {
            this.returnToken = returnToken;
            return this;
        }

        public ReturnPackageResponse build() {
            return new ReturnPackageResponse(shipmentId, returnToken);
        }
    }
}
