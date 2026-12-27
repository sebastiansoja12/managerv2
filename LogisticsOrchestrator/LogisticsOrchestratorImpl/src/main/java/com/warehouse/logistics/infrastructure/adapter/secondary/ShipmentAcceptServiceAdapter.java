package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.secondary.ShipmentAcceptServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.AcceptShipmentInDepartmentRequestDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.ShipmentAcceptanceCommunicationEvent;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

import java.time.Instant;

public class ShipmentAcceptServiceAdapter implements ShipmentAcceptServicePort {

    private final ShipmentLogisticsApiService shipmentLogisticsApiService;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final ObjectConvertToStringService objectConvertToStringService;

    public ShipmentAcceptServiceAdapter(final ShipmentLogisticsApiService shipmentLogisticsApiService,
                                        final ProcessHubEventPublisher processHubEventPublisher,
                                        final ObjectConvertToStringService objectConvertToStringService) {
        this.shipmentLogisticsApiService = shipmentLogisticsApiService;
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public ShipmentId acceptInDepartment(
            final ProcessId processId,
            final TrackingNumber trackingNumber,
            final SupplierCode deliveringSupplierCode) {
        final Instant startedAt = Instant.now();
        final String request = objectConvertToStringService.convertToString(
                new AcceptShipmentInDepartmentRequestDto(trackingNumber, deliveringSupplierCode));
        final ShipmentId shipmentId;
        try {
            shipmentId = shipmentLogisticsApiService
                    .acceptShipmentInDepartment(trackingNumber, deliveringSupplierCode).shipmentId();
        } catch (final RuntimeException exception) {
            processHubEventPublisher.publish(new ShipmentAcceptanceCommunicationEvent(processId,
                    ServiceType.LOGISTICS_ORCHESTRATOR, ServiceType.SHIPMENT_MANAGEMENT, ProcessType.ACCEPT,
                    ServiceCall.failed(startedAt, request, exception)));
            throw exception;
        }
        processHubEventPublisher.publish(new ShipmentAcceptanceCommunicationEvent(processId,
                ServiceType.LOGISTICS_ORCHESTRATOR, ServiceType.SHIPMENT_MANAGEMENT, ProcessType.ACCEPT,
                ServiceCall.succeeded(startedAt, request,
                        "AcceptShipmentInDepartmentResponse{shipmentId=%s}".formatted(shipmentId.getValue()))));
        return shipmentId;
    }
}
