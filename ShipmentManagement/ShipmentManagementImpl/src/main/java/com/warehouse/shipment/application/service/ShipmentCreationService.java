package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.primary.result.ShipmentCreateResponse;
import com.warehouse.shipment.application.port.secondary.Logger;
import com.warehouse.shipment.application.port.secondary.ShipmentPricingServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentRepository;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.event.ShipmentCreated;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.PricedShipment;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.conf.OperatorShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberPrefixMode;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

public class ShipmentCreationService {

    private final ShipmentRepository shipmentRepository;
    private final TrackingNumberGenerationService trackingNumberGenerationService;
    private final ShipmentPricingServicePort shipmentPricingServicePort;
    private final DomainEventPublisher domainEventPublisher;
    private final Logger logger;

    public ShipmentCreationService(final ShipmentRepository shipmentRepository,
                                   final TrackingNumberGenerationService trackingNumberGenerationService,
                                   final ShipmentPricingServicePort shipmentPricingServicePort,
                                   final DomainEventPublisher domainEventPublisher,
                                   final Logger logger) {
        this.shipmentRepository = shipmentRepository;
        this.trackingNumberGenerationService = trackingNumberGenerationService;
        this.shipmentPricingServicePort = shipmentPricingServicePort;
        this.domainEventPublisher = domainEventPublisher;
        this.logger = logger;
    }

    @Transactional
    public Result<ShipmentCreateResponse, ErrorCode> create(final ShipmentCreation creation) {
        final ShipmentCreateCommand command = creation.command();
        final OperatorShipmentConfiguration shipmentConfiguration = creation.configuration();
        final ShipmentWorkflowSettings workflowSettings = shipmentConfiguration.workflowSettings();
        final PickupMethod pickupMethod = command.getPickupMethod();

        final boolean paymentsEnabled = shipmentConfiguration.paymentsEnabled();
        PricedShipment pricedShipment = null;
        if (paymentsEnabled) {
            final Result<PricedShipment, ErrorCode> quote =
                    this.shipmentPricingServicePort.quote(command, creation.serviceLevel());
            if (quote.isFailure()) {
                return Result.failure(quote.getFailure());
            }
            pricedShipment = quote.getSuccess();
        }

        final ShipmentStatus initialStatus = pickupMethod.isPickupPointBased()
                ? ShipmentStatus.PLANNED
                : workflowSettings.defaultStatus();

        final boolean requiresTemporaryTrackingNumber = requiresTemporaryTrackingNumber(command, shipmentConfiguration);
        final ShipmentId shipmentId = ShipmentId.nextId();
        final TrackingNumber trackingNumber = requiresTemporaryTrackingNumber
                ? this.trackingNumberGenerationService.temporary()
                : this.trackingNumberGenerationService.generate(workflowSettings,
                        shipmentConfiguration.trackingNumberRule(), shipmentId, creation.targetDepartmentId());

        final Shipment shipment = new Shipment(
                shipmentId,
                creation.sender(),
                creation.recipient(),
                null,
                paymentsEnabled ? pricedShipment.gross() : null,
                false,
                command.getShipmentPriority(),
                trackingNumber,
                initialStatus,
                command.getDimensions(),
                command.getWeight(),
                command.getCustomerReference(),
                command.getContentDescription(),
                command.getDeclaredValue(),
                creation.serviceLevel(),
                command.getPackagingType(),
                command.getSource(),
                paymentsEnabled ? PaymentState.UNPAID : PaymentState.NOT_REQUIRED,
                paymentsEnabled ? pricedShipment.quoteId() : null,
                command.getBillingCustomerId()
        );

        this.shipmentRepository.createOrUpdate(shipment);
        this.logger.info("Shipment {} has been created at {} with priority {}",
                shipment.getShipmentId().getValue(), shipment.getCreatedAt(), shipment.getShipmentPriority());

        final ShipmentDeliveryPlan deliveryPlan = new ShipmentDeliveryPlan(
                creation.originDepartmentId(),
                creation.targetDepartmentId(),
                pickupMethod,
                command.getDeliveryMethod(),
                pickupMethod.isPickupPointBased() ? command.getPickupPointId() : null,
                command.getDeliveryMethod().isPickupPointBased() ? command.getDeliveryPickupPointId() : null);

        this.domainEventPublisher.publish(new ShipmentCreated(shipment.snapshot(), deliveryPlan, Instant.now()));

        return Result.success(new ShipmentCreateResponse(shipment.getExternalShipmentId(),
                shipment.getTrackingNumber().value(), paymentsEnabled));
    }

	private boolean requiresTemporaryTrackingNumber(final ShipmentCreateCommand command,
			final OperatorShipmentConfiguration shipmentConfiguration) {
        return command.getSource() == ShipmentSource.EXTERNAL
                && shipmentConfiguration.trackingNumberRule().prefixMode() == TrackingNumberPrefixMode.DEPARTMENT_CODE;
    }
}
