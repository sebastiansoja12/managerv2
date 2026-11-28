package com.warehouse.returntoken.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;

public class ReturnPackageResponse {
    private final ShipmentId shipmentId;
    private final ReturnToken returnToken;
    private CrossCourierDelivery crossCourierDelivery;

    public ReturnPackageResponse(final ShipmentId shipmentId, final ReturnToken returnToken,
                                 final CrossCourierDelivery crossCourierDelivery) {
        this.shipmentId = shipmentId;
        this.returnToken = returnToken;
        this.crossCourierDelivery = crossCourierDelivery;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public ReturnToken getReturnToken() {
        return returnToken;
    }

    public CrossCourierDelivery getCrossCourierDelivery() {
        return crossCourierDelivery;
    }

    public void updateCrossCourierDelivery(final CrossCourierDelivery crossCourierDelivery) {
        this.crossCourierDelivery = crossCourierDelivery;
    }

    public static ReturnPackageResponseBuilder builder() {
        return new ReturnPackageResponseBuilder();
    }

    public static class ReturnPackageResponseBuilder {

        private ShipmentId shipmentId;
        private ReturnToken returnToken;
        private CrossCourierDelivery crossCourierDelivery;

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

        public ReturnPackageResponseBuilder crossCourierDelivery(final CrossCourierDelivery crossCourierDelivery) {
            this.crossCourierDelivery = crossCourierDelivery;
            return this;
        }

        public ReturnPackageResponse build() {
            return new ReturnPackageResponse(shipmentId, returnToken, crossCourierDelivery);
        }
    }
}
