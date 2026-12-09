package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.shipment.infrastructure.ShipmentApiService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentIdentificationServiceAdapter implements ShipmentIdentificationServicePort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentIdentificationServiceAdapter.class);

    private final ShipmentApiService shipmentApiService;

    public ShipmentIdentificationServiceAdapter(final ShipmentApiService shipmentApiService) {
        this.shipmentApiService = shipmentApiService;
    }

    @Override
    public Optional<ReturnShipmentIdentity> identifyReturnShipment(final TrackingNumber returnTrackingNumber) {
        if (returnTrackingNumber == null || returnTrackingNumber.value() == null
                || returnTrackingNumber.value().isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(shipmentApiService.getShipment(
                            new TrackingNumber(returnTrackingNumber.value().trim())))
                    .filter(returnShipment -> returnShipment.relatedShipmentId() != null)
                    .map(returnShipment -> new ReturnShipmentIdentity(returnShipment.relatedShipmentId(),
                            returnShipment.shipmentId()));
        } catch (final RuntimeException exception) {
            log.warn("Return shipment with tracking number {} could not be identified: {}",
                    returnTrackingNumber.value(), exception.getMessage());
            return Optional.empty();
        }
    }
}
