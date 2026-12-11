package com.warehouse.deliveryreturn.domain.model;

import java.util.function.Function;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.vo.ReturnCourier;
import com.warehouse.deliveryreturn.domain.vo.ReturnItemDetails;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponseDetails;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;

class ReturnItem {

    private final TrackingNumber trackingNumber;

    private final DeliveryStatus deliveryStatus;

    private final ReturnToken returnToken;

    private ReturnCourier courier;

    private ReturnShipmentIdentity identity;

    private ReturnTokenValidationResult tokenValidation;

    ReturnItem(final ReturnItemDetails details) {
        this.trackingNumber = details.trackingNumber();
        this.deliveryStatus = details.deliveryStatus();
        this.returnToken = details.returnToken();
        this.courier = details.courier();
    }

    TrackingNumber trackingNumber() {
        return trackingNumber;
    }

    void identify(final ReturnShipmentIdentity identity) {
        this.identity = identity;
    }

    void assignCourier(final ReturnCourier courier) {
        this.courier = courier;
    }

    void verifyToken(final ProcessId processId,
                     final Function<ReturnTokenValidationRequest, ReturnTokenValidationResult> tokenValidator) {
        if (identity == null) {
            throw new IllegalStateException("Shipment has to be identified before its return token is verified");
        }
        this.tokenValidation = tokenValidator.apply(
                new ReturnTokenValidationRequest(processId, identity.returnShipmentId(), returnToken));
    }

    DeliveryReturnResponseDetails returnShipment(final Function<ReturnShipmentIdentity, ShipmentReturnResult> shipmentReturn) {
        if (tokenValidation == null) {
            throw new IllegalStateException("Return token has to be verified before the shipment is returned");
        }
        final ShipmentReturnResult returnResult = tokenValidation.valid()
                ? shipmentReturn.apply(identity)
                : ShipmentReturnResult.failed(tokenValidation.message());
        return new DeliveryReturnResponseDetails(new ReturnItemDetails(trackingNumber, deliveryStatus, courier, returnToken),
                identity.shipmentId(), returnResult);
    }
}
