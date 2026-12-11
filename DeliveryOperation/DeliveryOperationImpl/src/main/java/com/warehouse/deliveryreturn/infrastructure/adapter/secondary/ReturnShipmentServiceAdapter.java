package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnShipmentServicePort;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.ReturnShipmentRequestDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.ReturnShipmentResponseDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.ShipmentIdDto;
import com.warehouse.xmlconverter.XmlToStringService;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ShipmentReturnCommunicationEvent;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnResponseDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReturnShipmentServiceAdapter implements ReturnShipmentServicePort {

    private static final Logger log = LoggerFactory.getLogger(ReturnShipmentServiceAdapter.class);

    private final ShipmentApiService shipmentApiService;
    private final ProcessHubEventPublisher processHubEventPublisher;
    private final XmlToStringService xmlToStringService;

    public ReturnShipmentServiceAdapter(final ShipmentApiService shipmentApiService,
                                        final ProcessHubEventPublisher processHubEventPublisher,
                                        final XmlToStringService xmlToStringService) {
        this.shipmentApiService = shipmentApiService;
        this.processHubEventPublisher = processHubEventPublisher;
        this.xmlToStringService = xmlToStringService;
    }

    @Override
    public ShipmentReturnResult returnShipment(final ProcessId processId, final ReturnShipmentIdentity identity) {
        final ShipmentId shipmentId = identity.shipmentId();
        final String requestLog = xmlToStringService.convertToString(new ReturnShipmentRequestDto(
                new ShipmentIdDto(shipmentId.getValue()), new ShipmentIdDto(identity.returnShipmentId().getValue())));
        try {
            final ShipmentReturnResponseDto response = shipmentApiService.returnShipment(shipmentId,
                    identity.returnShipmentId());
            publishCommunication(processId, requestLog, xmlToStringService.convertToString(
                    new ReturnShipmentResponseDto(response.newShipmentId() == null
                            ? null
                            : new ShipmentIdDto(response.newShipmentId().getValue()),
                            response.newTrackingNumber())), null);
            return ShipmentReturnResult.returned(response.newShipmentId(),
                    response.newTrackingNumber() == null ? null : new TrackingNumber(response.newTrackingNumber()));
        } catch (final RuntimeException exception) {
            log.warn("Shipment {} could not be returned: {}", shipmentId.getValue(), exception.getMessage());
            publishCommunication(processId, requestLog, null, exception.getMessage());
            return ShipmentReturnResult.failed(exception.getMessage());
        }
    }

    private void publishCommunication(final ProcessId processId,
                                      final String requestLog,
                                      final String responseLog,
                                      final String faultDescription) {
        if (processId == null || processHubEventPublisher == null) {
            return;
        }
        processHubEventPublisher.publish(new ShipmentReturnCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.SHIPMENT_MANAGEMENT,
                ProcessType.RETURN,
                LocalDateTime.now(),
                requestLog,
                responseLog,
                faultDescription
        ));
    }
}
