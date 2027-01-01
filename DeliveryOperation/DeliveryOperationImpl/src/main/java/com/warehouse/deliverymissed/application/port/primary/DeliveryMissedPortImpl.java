package com.warehouse.deliverymissed.application.port.primary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.application.port.primary.command.DeliveryMissedRequest;
import com.warehouse.deliverymissed.application.port.primary.result.DeliveryMissedResponse;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryMissedDetailsRepository;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentNotificationServicePort;
import com.warehouse.deliverymissed.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliverymissed.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineService;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DeliveryMissedPortImpl implements DeliveryMissedPort {

    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort;
    private final DeliveryInstructionServicePort deliveryInstructionServicePort;
    private final DeliveryMissedDetailsRepository deliveryMissedDetailsRepository;
    private final DeliveryMissedFactory deliveryMissedFactory;
    private final SuggestedActionDetermineService suggestedActionDetermineService;
    private final SupplierConfigurationServicePort supplierConfigurationServicePort;
    private final ShipmentNotificationServicePort shipmentNotificationServicePort;

    private final Clock clock;

    public DeliveryMissedPortImpl(final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
                                  final DeliveryInstructionServicePort deliveryInstructionServicePort,
                                  final DeliveryMissedDetailsRepository deliveryMissedDetailsRepository,
                                  final DeliveryMissedFactory deliveryMissedFactory,
                                  final SuggestedActionDetermineService suggestedActionDetermineService,
                                  final SupplierConfigurationServicePort supplierConfigurationServicePort,
                                  final ShipmentNotificationServicePort shipmentNotificationServicePort,
                                  final Clock clock) {
        this.shipmentIdentificationServicePort = shipmentIdentificationServicePort;
        this.deliveryInstructionServicePort = deliveryInstructionServicePort;
        this.deliveryMissedDetailsRepository = deliveryMissedDetailsRepository;
        this.deliveryMissedFactory = deliveryMissedFactory;
        this.suggestedActionDetermineService = suggestedActionDetermineService;
        this.supplierConfigurationServicePort = supplierConfigurationServicePort;
        this.shipmentNotificationServicePort = shipmentNotificationServicePort;
        this.clock = clock;
    }

    @Override
    public DeliveryMissedResponse process(final DeliveryMissedRequest request) {
        final Map<ShipmentId, TrackingNumber> trackingNumbers = new LinkedHashMap<>();
        for (final TrackingNumber trackingNumber : request.trackingNumbers()) {
            final ShipmentId shipmentId = this.shipmentIdentificationServicePort
                    .findShipmentId(request.processId(), trackingNumber)
                    .orElseThrow(() -> new ShipmentNotIdentifiedException(trackingNumber));
            trackingNumbers.putIfAbsent(shipmentId, trackingNumber);
        }
        final List<ShipmentId> shipmentIds = List.copyOf(trackingNumbers.keySet());
        final Map<ShipmentId, DeliveryMissedInstruction> deliveryMissedInstructions =
                this.deliveryInstructionServicePort.getDeliveryInstructions(request.processId(), shipmentIds);
        final int maxDeliveryAttempts = this.supplierConfigurationServicePort
                .getMaxDeliveryAttempts(request.processId(), ProcessType.MISS);
        final Instant startOfToday = LocalDate.now(clock).atStartOfDay(clock.getZone()).toInstant();
        final List<DeliveryMissed> deliveryMisses = shipmentIds.stream()
                .map(shipmentId -> this.deliveryMissedFactory.create(shipmentId,
                        trackingNumbers.get(shipmentId),
                        this.deliveryMissedDetailsRepository.countAttemptsBefore(shipmentId, startOfToday),
                        deliveryMissedInstructions.getOrDefault(shipmentId, DeliveryMissedInstruction.none(shipmentId)),
                        maxDeliveryAttempts))
                .toList();

        final List<DeliveryMissed> newAttempts = deliveryMisses.stream()
                .filter(deliveryMissed -> !this.deliveryMissedDetailsRepository.exists(deliveryMissed.shipmentId(),
                        deliveryMissed.deliveryAttemptNumber()))
                .toList();
        this.deliveryMissedDetailsRepository.saveAll(newAttempts);
        newAttempts.forEach(deliveryMissed -> this.shipmentNotificationServicePort
                .notifyDeliveryAttemptFailed(request.processId(), deliveryMissed.shipmentId()));

        final List<DeliveryMissedResponseDetails> deliveryMissedResponseDetails = this.suggestedActionDetermineService
                .determineSuggestedActions(deliveryMisses);
        return new DeliveryMissedResponse(deliveryMissedResponseDetails, request.deviceInformation());
    }

    @Override
    public boolean isAttemptLimitReached(final ProcessId processId, final ShipmentId shipmentId) {
        final int maxDeliveryAttempts = this.supplierConfigurationServicePort
                .getMaxDeliveryAttempts(processId, ProcessType.OUT_FOR_DELIVERY);
        return this.deliveryMissedDetailsRepository.countAttempts(shipmentId).reached(maxDeliveryAttempts);
    }
}
