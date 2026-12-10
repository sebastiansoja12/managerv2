package com.warehouse.logistics.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentIdentificationServiceAdapter implements ShipmentIdentificationServicePort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentIdentificationServiceAdapter.class);

    private final ShipmentLogisticsApiService shipmentLogisticsApiService;

    public ShipmentIdentificationServiceAdapter(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        this.shipmentLogisticsApiService = shipmentLogisticsApiService;
    }

    @Override
    public Optional<TrackingNumber> findTrackingNumber(final ShipmentId shipmentId) {
        try {
            return Optional.ofNullable(shipmentLogisticsApiService.getShipment(shipmentId))
                    .map(ShipmentDetailsDto::trackingNumber)
                    .map(TrackingNumber::new);
        } catch (final RuntimeException exception) {
            log.warn("Tracking number for shipment {} could not be identified: {}",
                    shipmentId.getValue(), exception.getMessage());
            return Optional.empty();
        }
    }
}
