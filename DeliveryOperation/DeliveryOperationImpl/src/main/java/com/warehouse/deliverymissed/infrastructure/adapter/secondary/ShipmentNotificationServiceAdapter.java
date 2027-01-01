package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentNotificationServicePort;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.api.DeliveryAttemptNotificationRequestDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryAttemptNotificationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

public class ShipmentNotificationServiceAdapter implements ShipmentNotificationServicePort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentNotificationServiceAdapter.class);

    private final ShipmentApiService shipmentApiService;
    private final ProcessHubEventPublisher processHubEventPublisher;
    private final ObjectConvertToStringService objectConvertToStringService;

    public ShipmentNotificationServiceAdapter(final ShipmentApiService shipmentApiService,
                                              final ProcessHubEventPublisher processHubEventPublisher,
                                              final ObjectConvertToStringService objectConvertToStringService) {
        this.shipmentApiService = shipmentApiService;
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public void notifyDeliveryAttemptFailed(final ProcessId processId, final ShipmentId shipmentId) {
        final String requestLog = objectConvertToStringService.convertToString(
                new DeliveryAttemptNotificationRequestDto(shipmentId));
        final Instant startedAt = Instant.now();
        try {
            shipmentApiService.notifyDeliveryAttemptFailed(shipmentId);
        } catch (final RuntimeException exception) {
            publishCommunication(processId, ServiceCall.failed(startedAt, requestLog, exception));
            log.warn("Shipment {} could not be notified about failed delivery attempt: {}", shipmentId.getValue(),
                    exception.getMessage());
            return;
        }
        publishCommunication(processId, ServiceCall.succeeded(startedAt, requestLog, null));
    }

    private void publishCommunication(final ProcessId processId, final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new DeliveryAttemptNotificationCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.SHIPMENT_MANAGEMENT,
                ProcessType.MISS,
                serviceCall));
    }
}
