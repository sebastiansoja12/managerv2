package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.api.ShipmentIdentificationRequestDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.ShipmentIdentificationCommunicationEvent;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentIdentificationServiceAdapter implements ShipmentIdentificationServicePort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentIdentificationServiceAdapter.class);

    private final ShipmentApiService shipmentApiService;
    private final ProcessHubEventPublisher processHubEventPublisher;
    private final ObjectConvertToStringService objectConvertToStringService;

    public ShipmentIdentificationServiceAdapter(final ShipmentApiService shipmentApiService,
                                                final ProcessHubEventPublisher processHubEventPublisher,
                                                final ObjectConvertToStringService objectConvertToStringService) {
        this.shipmentApiService = shipmentApiService;
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public Optional<ShipmentId> findShipmentId(final ProcessId processId, final TrackingNumber trackingNumber) {
        if (trackingNumber == null || trackingNumber.value() == null || trackingNumber.value().isBlank()) {
            return Optional.empty();
        }
        final TrackingNumber normalizedTrackingNumber = new TrackingNumber(trackingNumber.value().trim());
        final String requestLog = objectConvertToStringService.convertToString(
                new ShipmentIdentificationRequestDto(normalizedTrackingNumber));
        final ShipmentTrackingDto tracking;
        final Instant startedAt = Instant.now();
        try {
            tracking = shipmentApiService.getShipmentTracking(normalizedTrackingNumber);
        } catch (final RuntimeException exception) {
            publishCommunication(processId, ServiceCall.failed(startedAt, requestLog, exception));
            log.warn("Shipment with tracking number {} could not be identified: {}",
                    trackingNumber.value(), exception.getMessage());
            return Optional.empty();
        }
        publishCommunication(processId, ServiceCall.succeeded(startedAt, requestLog,
                objectConvertToStringService.convertToString(tracking)));
        return Optional.ofNullable(tracking).map(ShipmentTrackingDto::shipmentId);
    }

    private void publishCommunication(final ProcessId processId,
                                      final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new ShipmentIdentificationCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.SHIPMENT_MANAGEMENT,
                ProcessType.MISS,
                serviceCall));
    }
}
