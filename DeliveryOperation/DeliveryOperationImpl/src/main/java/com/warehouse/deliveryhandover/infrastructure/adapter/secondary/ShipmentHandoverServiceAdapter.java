package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import java.time.Instant;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.application.port.secondary.ShipmentHandoverServicePort;
import com.warehouse.deliveryhandover.domain.vo.HandoverResponse;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;
import com.warehouse.logisticsdelivery.api.DeliveryApiService;
import com.warehouse.logisticsdelivery.api.dto.RecipientSignatureRequestDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.ShipmentHandoverCommunicationEvent;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.shipment.infrastructure.dto.HandoverReceiptDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentHandoverRequestDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionOperations;

import java.util.List;
import java.util.Optional;

public class ShipmentHandoverServiceAdapter implements ShipmentHandoverServicePort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentHandoverServiceAdapter.class);

    private final ShipmentApiService shipmentApiService;

    private final DeliveryApiService deliveryApiService;

    private final TransactionOperations transactionOperations;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final ObjectConvertToStringService objectConvertToStringService;

    public ShipmentHandoverServiceAdapter(final ShipmentApiService shipmentApiService,
                                          final DeliveryApiService deliveryApiService,
                                          final TransactionOperations transactionOperations,
                                          final ProcessHubEventPublisher processHubEventPublisher,
                                          final ObjectConvertToStringService objectConvertToStringService) {
        this.shipmentApiService = shipmentApiService;
        this.deliveryApiService = deliveryApiService;
        this.transactionOperations = transactionOperations;
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public Optional<ShipmentId> findShipmentId(final TrackingNumber trackingNumber) {
        return Optional.ofNullable(shipmentApiService.findShipmentIds(List.of(trackingNumber)).get(trackingNumber));
    }

    @Override
    public HandoverResponse handOver(final ProcessId processId,
                                     final TrackingNumber trackingNumber,
                                     final RecipientConfirmation recipientConfirmation) {
        final ShipmentHandoverRequestDto request = new ShipmentHandoverRequestDto(trackingNumber,
                recipientConfirmation.signed() ? SignatureId.nextId() : null,
                new HandoverReceiptDto(recipientConfirmation.handoverPlace(), recipientConfirmation.receivedBy(),
                        recipientConfirmation.note()));
        final String requestLog = objectConvertToStringService.convertToString(request);
        final Instant startedAt = Instant.now();
        try {
            final ShipmentDetailsDto shipment = transactionOperations.execute(
                    status -> handOverWithSignature(request, recipientConfirmation));
            final HandoverResponse handoverResponse = HandoverResponse.handedOver(trackingNumber, shipment.shipmentId());
            publishCommunication(processId, ServiceCall.succeeded(startedAt, requestLog, formatResponse(shipment)));
            log.info("Shipment {} handed over to recipient", shipment.shipmentId().getValue());
            return handoverResponse;
        } catch (final RuntimeException exception) {
            log.warn("Shipment with tracking number {} could not be handed over: {}",
                    trackingNumber.value(), exception.getMessage());
            publishCommunication(processId, ServiceCall.failed(startedAt, requestLog, exception));
            return HandoverResponse.failed(trackingNumber, exception.getMessage());
        }
    }

    private ShipmentDetailsDto handOverWithSignature(final ShipmentHandoverRequestDto request,
                                                     final RecipientConfirmation recipientConfirmation) {
        final ShipmentId shipmentId = shipmentApiService.getShipment(request.trackingNumber()).shipmentId();
        deliveryApiService.registerRecipientSignature(new RecipientSignatureRequestDto(shipmentId,
                request.signatureId(), recipientConfirmation.recipientName(), recipientConfirmation.signature()));
        return shipmentApiService.handOverShipment(request);
    }

    private void publishCommunication(final ProcessId processId,
                                      final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new ShipmentHandoverCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.SHIPMENT_MANAGEMENT,
                ProcessType.HANDOVER,
                serviceCall));
    }

    private String formatResponse(final ShipmentDetailsDto shipment) {
        return "HandoverShipmentResponse{shipmentId=%s, shipmentStatus=%s}"
                .formatted(shipment.shipmentId().getValue(), shipment.status());
    }
}
