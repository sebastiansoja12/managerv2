package com.warehouse.logistics.application.service;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryDetail;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentOutForDeliveryServicePort;
import com.warehouse.logistics.domain.vo.ProcessCommunication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentOutForDeliveryDispatcher {

    private static final Logger log = LoggerFactory.getLogger(ShipmentOutForDeliveryDispatcher.class);

    private final ShipmentOutForDeliveryServicePort shipmentOutForDeliveryServicePort;

    private final DeliveryServicePort deliveryServicePort;

    private final ProcessHubServicePort processHubServicePort;

    public ShipmentOutForDeliveryDispatcher(final ShipmentOutForDeliveryServicePort shipmentOutForDeliveryServicePort,
                                            final DeliveryServicePort deliveryServicePort,
                                            final ProcessHubServicePort processHubServicePort) {
        this.shipmentOutForDeliveryServicePort = shipmentOutForDeliveryServicePort;
        this.deliveryServicePort = deliveryServicePort;
        this.processHubServicePort = processHubServicePort;
    }

    public ShipmentOutForDeliveryDetail dispatch(final ProcessId processId,
                                                 final TrackingNumber trackingNumber,
                                                 final SupplierId courierId) {
        final Instant startedAt = Instant.now();
        final String request = "SendShipmentOutForDeliveryRequest{trackingNumber=%s}".formatted(trackingNumber.value());
        try {
            final ShipmentId shipmentId = shipmentOutForDeliveryServicePort.findShipmentId(trackingNumber);
            deliveryServicePort.getCourierAssignment(shipmentId).ensureCanBeSentOutBy(courierId);
            shipmentOutForDeliveryServicePort.sendOutForDelivery(trackingNumber);
            processHubServicePort.registerShipmentOutForDelivery(ProcessCommunication.succeeded(processId,
                    ProcessType.OUT_FOR_DELIVERY, ServiceType.SHIPMENT_MANAGEMENT, startedAt, request,
                    "SendShipmentOutForDeliveryResponse{shipmentId=%s}".formatted(shipmentId.getValue())));
            log.info("Shipment {} sent out for delivery by courier {}", shipmentId.getValue(), courierId.value());
            return ShipmentOutForDeliveryDetail.sentOut(trackingNumber, shipmentId);
        } catch (final RuntimeException exception) {
            log.warn("Shipment with tracking number {} could not be sent out for delivery: {}",
                    trackingNumber.value(), exception.getMessage());
            processHubServicePort.registerShipmentOutForDelivery(ProcessCommunication.failed(processId,
                    ProcessType.OUT_FOR_DELIVERY, ServiceType.SHIPMENT_MANAGEMENT, startedAt, request, exception));
            return ShipmentOutForDeliveryDetail.failed(trackingNumber, exception.getMessage());
        }
    }
}
