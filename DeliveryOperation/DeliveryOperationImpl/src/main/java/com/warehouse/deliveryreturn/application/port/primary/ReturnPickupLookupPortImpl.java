package com.warehouse.deliveryreturn.application.port.primary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnLabelServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnLookupServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreturn.domain.vo.IdentifiedShipment;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;
import com.warehouse.deliveryreturn.application.port.primary.result.ReturnPickupResult;
import com.warehouse.deliveryreturn.application.port.primary.command.ReturnPickupLookupCommand;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;

public class ReturnPickupLookupPortImpl implements ReturnPickupLookupPort {

    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort;
    private final ReturnLookupServicePort returnLookupServicePort;
    private final ReturnLabelServicePort returnLabelServicePort;

    public ReturnPickupLookupPortImpl(final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
                                      final ReturnLookupServicePort returnLookupServicePort,
                                      final ReturnLabelServicePort returnLabelServicePort) {
        this.shipmentIdentificationServicePort = shipmentIdentificationServicePort;
        this.returnLookupServicePort = returnLookupServicePort;
        this.returnLabelServicePort = returnLabelServicePort;
    }

    @Override
    public ReturnPickupResult lookup(final ReturnPickupLookupCommand command) {
        final ReturnToken returnToken = command.returnToken().trimmed();
        if (!returnToken.hasValidFormat()) {
            throw new ReturnPickupLookupException(ReturnPickupLookupFailure.INVALID_TOKEN_FORMAT);
        }
        final ShipmentId originalShipmentId = command.scannedTrackingNumber() == null
                ? null
                : shipmentIdentificationServicePort.identify(command.scannedTrackingNumber())
                        .map(IdentifiedShipment::originalShipmentId)
                        .orElseThrow(() -> new ReturnPickupLookupException(ReturnPickupLookupFailure.NOT_FOUND));
        final ReturnLookupResult lookupResult = returnLookupServicePort.lookup(originalShipmentId,
                returnToken, command.deviceId());
        return new ReturnPickupResult(lookupResult.returnShipmentId(), returnLabelServicePort.label(lookupResult));
    }
}
