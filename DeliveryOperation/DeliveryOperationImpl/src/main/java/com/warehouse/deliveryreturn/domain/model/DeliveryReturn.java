package com.warehouse.deliveryreturn.domain.model;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliveryreturn.domain.vo.ReturnCourier;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponseDetails;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;

public class DeliveryReturn {

    private final ProcessId processId;

    private final ReturnCourier deviceCourier;

    private final List<ReturnItem> items;

    private DeliveryReturn(final ProcessId processId, final ReturnCourier deviceCourier, final List<ReturnItem> items) {
        this.processId = processId;
        this.deviceCourier = deviceCourier;
        this.items = List.copyOf(items);
    }

    static DeliveryReturn issue(final ProcessId processId,
                                final ReturnCourier deviceCourier,
                                final List<ReturnItem> items) {
        return new DeliveryReturn(processId, deviceCourier, items);
    }

    public void identifyShipments(
            final Function<TrackingNumber, Optional<ReturnShipmentIdentity>> shipmentIdentification) {
        items.forEach(item -> item.identify(shipmentIdentification.apply(item.trackingNumber())
                .orElseThrow(() -> new ShipmentNotIdentifiedException(item.trackingNumber()))));
    }

    public void copyCourierFromDevice(final boolean copyFromDevice) {
        if (!copyFromDevice || deviceCourier == null) {
            return;
        }
        items.forEach(item -> item.assignCourier(deviceCourier));
    }

    public void verifyTokens(
            final Function<ReturnTokenValidationRequest, ReturnTokenValidationResult> tokenValidator) {
        items.forEach(item -> item.verifyToken(processId, tokenValidator));
    }

    public List<DeliveryReturnResponseDetails> returnShipments(
            final Function<ReturnShipmentIdentity, ShipmentReturnResult> shipmentReturn) {
        return items.stream()
                .map(item -> item.returnShipment(shipmentReturn))
                .toList();
    }
}
