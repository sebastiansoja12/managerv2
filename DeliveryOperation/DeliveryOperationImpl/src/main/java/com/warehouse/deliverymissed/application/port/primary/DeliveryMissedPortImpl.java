package com.warehouse.deliverymissed.application.port.primary;

import java.util.List;
import java.util.Map;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.application.port.primary.command.DeliveryMissedRequest;
import com.warehouse.deliverymissed.application.port.primary.result.DeliveryMissedResponse;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryMissedDetailsRepository;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliverymissed.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineService;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;

public class DeliveryMissedPortImpl implements DeliveryMissedPort {

    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort;
    private final DeliveryInstructionServicePort deliveryInstructionServicePort;
    private final DeliveryMissedDetailsRepository deliveryMissedDetailsRepository;
    private final DeliveryMissedFactory deliveryMissedFactory;
    private final SuggestedActionDetermineService suggestedActionDetermineService;

    public DeliveryMissedPortImpl(final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
                                  final DeliveryInstructionServicePort deliveryInstructionServicePort,
                                  final DeliveryMissedDetailsRepository deliveryMissedDetailsRepository,
                                  final DeliveryMissedFactory deliveryMissedFactory,
                                  final SuggestedActionDetermineService suggestedActionDetermineService) {
        this.shipmentIdentificationServicePort = shipmentIdentificationServicePort;
        this.deliveryInstructionServicePort = deliveryInstructionServicePort;
        this.deliveryMissedDetailsRepository = deliveryMissedDetailsRepository;
        this.deliveryMissedFactory = deliveryMissedFactory;
        this.suggestedActionDetermineService = suggestedActionDetermineService;
    }

    @Override
    public DeliveryMissedResponse process(final DeliveryMissedRequest request) {
        final List<ShipmentId> shipmentIds = request.trackingNumbers().stream()
                .map(trackingNumber -> this.shipmentIdentificationServicePort.findShipmentId(request.processId(), trackingNumber)
                        .orElseThrow(() -> new ShipmentNotIdentifiedException(trackingNumber)))
                .toList();
        final Map<ShipmentId, DeliveryMissedInstruction> deliveryMissedInstructions =
                this.deliveryInstructionServicePort.getDeliveryInstructions(request.processId(), shipmentIds);
        final List<DeliveryMissed> deliveryMisses = shipmentIds.stream()
                .map(shipmentId -> this.deliveryMissedFactory.create(shipmentId,
                        this.deliveryMissedDetailsRepository.countAttempts(shipmentId),
                        deliveryMissedInstructions.getOrDefault(shipmentId, DeliveryMissedInstruction.none(shipmentId))))
                .toList();
        final List<DeliveryMissedResponseDetails> deliveryMissedResponseDetails = this.suggestedActionDetermineService
                .determineSuggestedActions(deliveryMisses);
        return new DeliveryMissedResponse(deliveryMissedResponseDetails, request.deviceInformation());
    }
}
