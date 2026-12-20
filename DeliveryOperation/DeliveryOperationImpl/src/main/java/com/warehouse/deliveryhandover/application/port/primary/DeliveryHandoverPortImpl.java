package com.warehouse.deliveryhandover.application.port.primary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.application.port.primary.command.DeliveryHandoverRequest;
import com.warehouse.deliveryhandover.application.port.primary.result.DeliveryHandoverResponse;
import com.warehouse.deliveryhandover.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.ProcessHubServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.ShipmentHandoverServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryhandover.application.service.HandoverCodeVerifier;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.model.DeliveryHandover;
import com.warehouse.deliveryhandover.domain.validator.DeliveryScanValidator;
import com.warehouse.deliveryhandover.domain.vo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeliveryHandoverPortImpl implements DeliveryHandoverPort {

    private static final Logger log = LoggerFactory.getLogger(DeliveryHandoverPortImpl.class);

    private final ShipmentHandoverServicePort shipmentHandoverServicePort;

    private final SupplierConfigurationServicePort supplierConfigurationServicePort;

    private final OperatorConfigurationServicePort operatorConfigurationServicePort;

    private final HandoverCodeVerifier handoverCodeVerifier;

    private final DeliveryScanValidator deliveryScanValidator;

    private final ProcessHubServicePort processHubServicePort;

    public DeliveryHandoverPortImpl(final ShipmentHandoverServicePort shipmentHandoverServicePort,
                                    final SupplierConfigurationServicePort supplierConfigurationServicePort,
                                    final OperatorConfigurationServicePort operatorConfigurationServicePort,
                                    final HandoverCodeVerifier handoverCodeVerifier,
                                    final DeliveryScanValidator deliveryScanValidator,
                                    final ProcessHubServicePort processHubServicePort) {
        this.shipmentHandoverServicePort = shipmentHandoverServicePort;
        this.supplierConfigurationServicePort = supplierConfigurationServicePort;
        this.operatorConfigurationServicePort = operatorConfigurationServicePort;
        this.handoverCodeVerifier = handoverCodeVerifier;
        this.deliveryScanValidator = deliveryScanValidator;
        this.processHubServicePort = processHubServicePort;
    }

    @Override
    public DeliveryHandoverResponse handOver(final DeliveryHandoverRequest request) {
        final ProcessId processId = request.processId();
        final RecipientConfirmation confirmation = new RecipientConfirmation(request.recipientName(), request.signature(),
                request.handoverPlace(), request.handoverNote());
        final DeliveryHandover handover = new DeliveryHandover(processId, request.shipments(), confirmation,
                request.registeredOffline());
        final SupplierConfigRequirements supplierRequirements =
                supplierConfigurationServicePort.getSupplierConfigRequirements(processId);
        final HandoverRequirements requirements = new HandoverRequirements(
                supplierRequirements.signatureRequired(),
                operatorConfigurationServicePort.getReceiverPolicy(processId),
                supplierRequirements.deliveryScanRequired(),
                supplierRequirements.skipInvalidShipments(),
                supplierRequirements.proofOfDeliveryRequired());

        final List<HandoverResponse> results = new ArrayList<>();
        for (final HandoverShipment shipment : handover.shipments()) {
            final Optional<HandoverFailureReason> scanRefusal =
                    deliveryScanValidator.validate(shipment, handover, requirements);
            scanRefusal.ifPresent(reason ->
                    processHubServicePort.registerHandoverRejection(processId, shipment, reason));

            Optional<HandoverFailureReason> refusalReason = scanRefusal
                    .or(() -> handover.refusalReason(shipment, requirements));
            if (refusalReason.isEmpty() && handover.requiresHandoverToken(requirements)) {
                refusalReason = handoverCodeVerifier.verify(handover, shipment);
            }

            refusalReason.ifPresentOrElse(
                    reason -> results.add(HandoverResponse.failed(shipment.trackingNumber(), reason)),
                    () -> results.add(shipmentHandoverServicePort.handOver(processId, shipment.trackingNumber(),
                            confirmation)));
        }

        log.info("Handover process {} finished: {} of {} shipments handed over", processId.value(),
                results.stream().filter(HandoverResponse::handedOver).count(), results.size());
        return new DeliveryHandoverResponse(results, confirmation.signed());
    }
}
