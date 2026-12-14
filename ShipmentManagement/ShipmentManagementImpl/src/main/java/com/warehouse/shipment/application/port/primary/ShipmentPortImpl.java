package com.warehouse.shipment.application.port.primary;

import com.warehouse.commonassets.identificator.DepartmentId;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.shipment.domain.service.ShipmentFeatureValidationService;
import com.warehouse.shipment.domain.vo.ShipmentServiceProfile;
import com.warehouse.shipment.application.service.ShipmentAddressChangeService;
import com.warehouse.shipment.application.service.ShipmentCreation;
import com.warehouse.shipment.application.service.ShipmentCreationService;
import com.warehouse.shipment.application.service.ShipmentPaymentService;
import com.warehouse.shipment.application.port.primary.command.*;
import com.warehouse.shipment.application.port.primary.result.ShipmentCreateResponse;
import com.warehouse.shipment.application.port.primary.result.ShipmentRerouteResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentRejectionResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentReturnRequestResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentRouteLog;
import com.warehouse.shipment.application.port.secondary.*;
import com.warehouse.shipment.application.service.DepartmentCountryAvailabilityService;
import com.warehouse.shipment.application.service.ShipmentDepartmentResolutionService;
import com.warehouse.shipment.application.service.ShipmentResultFactory;
import com.warehouse.shipment.application.service.TrackingNumberGenerationService;
import com.warehouse.shipment.application.service.delivery.ShipmentDeliveryStrategyResolver;
import com.warehouse.shipment.application.service.status.ShipmentStatusChangeStrategyResolver;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PersonType;
import com.warehouse.shipment.domain.event.*;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFactory;
import com.warehouse.shipment.domain.service.AddressValidationService;
import com.warehouse.shipment.domain.service.ShipmentStateValidatorService;
import com.warehouse.shipment.domain.service.ShipmentStateValidatorServiceImpl;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.shipment.domain.vo.Dimensions;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.ShipmentOwnerContext;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;
import com.warehouse.shipment.domain.vo.Weight;
import com.warehouse.shipment.domain.vo.conf.OperatorShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentMetrics;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

public class ShipmentPortImpl implements ShipmentPort {

    private final ShipmentRepository shipmentRepository;
    private final Logger logger;
    private final DepartmentCountryAvailabilityService departmentCountryAvailabilityService;
    private final ShipmentResultFactory shipmentResultFactory;
    private final TrackingNumberGenerationService trackingNumberGenerationService;
    private final ShipmentConfigurationPort shipmentConfigurationPort;
    private final ShipmentDeliveryStrategyResolver shipmentDeliveryStrategyResolver;
    private final ShipmentStatusChangeStrategyResolver shipmentStatusChangeStrategyResolver;
    private final DomainEventPublisher domainEventPublisher;
    private final ShipmentDepartmentResolutionService shipmentDepartmentResolutionService;
    private final AddressValidationService addressValidationService;
    private final PostalCodeServicePort postalCodeServicePort;
    private final OperatorServicePort operatorServicePort;
    private final ShipmentCreationService shipmentCreationService;
    private final ShipmentAddressChangeService shipmentAddressChangeService;

    private final ShipmentPaymentService shipmentPaymentService;
    private final ShipmentFactory shipmentFactory;
    private final ShipmentStateValidatorService shipmentStateValidatorService = new ShipmentStateValidatorServiceImpl();

    private final ShipmentFeatureValidationService shipmentFeatureValidationService;

    public ShipmentPortImpl(final ShipmentRepository shipmentRepository,
                            final Logger logger,
                            final DepartmentCountryAvailabilityService departmentCountryAvailabilityService,
                            final ShipmentResultFactory shipmentResultFactory,
                            final TrackingNumberGenerationService trackingNumberGenerationService,
                            final ShipmentConfigurationPort shipmentConfigurationPort,
                            final ShipmentDeliveryStrategyResolver shipmentDeliveryStrategyResolver,
                            final ShipmentStatusChangeStrategyResolver shipmentStatusChangeStrategyResolver,
                            final DomainEventPublisher domainEventPublisher,
                            final ShipmentDepartmentResolutionService shipmentDepartmentResolutionService,
                            final AddressValidationService addressValidationService,
                            final PostalCodeServicePort postalCodeServicePort,
                            final OperatorServicePort operatorServicePort,
                            final ShipmentCreationService shipmentCreationService,
                            final ShipmentAddressChangeService shipmentAddressChangeService,
                            final ShipmentPaymentService shipmentPaymentService,
                            final ShipmentFactory shipmentFactory,
                            final ShipmentFeatureValidationService shipmentFeatureValidationService) {
        this.shipmentRepository = shipmentRepository;
        this.shipmentFeatureValidationService = shipmentFeatureValidationService;
        this.logger = logger;
        this.departmentCountryAvailabilityService = departmentCountryAvailabilityService;
        this.shipmentResultFactory = shipmentResultFactory;
        this.trackingNumberGenerationService = trackingNumberGenerationService;
        this.shipmentConfigurationPort = shipmentConfigurationPort;
        this.shipmentDeliveryStrategyResolver = shipmentDeliveryStrategyResolver;
        this.shipmentStatusChangeStrategyResolver = shipmentStatusChangeStrategyResolver;
        this.domainEventPublisher = domainEventPublisher;
        this.shipmentDepartmentResolutionService = shipmentDepartmentResolutionService;
        this.addressValidationService = addressValidationService;
        this.postalCodeServicePort = postalCodeServicePort;
        this.operatorServicePort = operatorServicePort;
        this.shipmentCreationService = shipmentCreationService;
        this.shipmentAddressChangeService = shipmentAddressChangeService;
        this.shipmentPaymentService = shipmentPaymentService;
        this.shipmentFactory = shipmentFactory;
    }

    @Override
    public Result<ShipmentCreateResponse, ErrorCode> ship(final ShipmentCreateCommand command) {
        final OperatorShipmentConfiguration shipmentConfiguration = currentConfiguration();

        final Result<Party, ErrorCode> senderWithCountry =
                assignCountry(command.getSender(), ErrorCode.SENDER_POSTAL_CODE_NOT_FOUND);
        if (senderWithCountry.isFailure()) {
            return Result.failure(senderWithCountry.getFailure());
        }

        final Result<Party, ErrorCode> recipientWithCountry =
                assignCountry(command.getRecipient(), ErrorCode.RECIPIENT_POSTAL_CODE_NOT_FOUND);
        if (recipientWithCountry.isFailure()) {
            return Result.failure(recipientWithCountry.getFailure());
        }

        final Party sender = senderWithCountry.getSuccess();
        final Party recipient = recipientWithCountry.getSuccess();

        final Result<Void, ErrorCode> addressValidation = this.addressValidationService.validateAddresses(
                Address.from(sender), Address.from(recipient), shipmentConfiguration.validationRules());
        if (addressValidation.isFailure()) {
            return Result.failure(addressValidation.getFailure());
        }

        final Result<Void, ErrorCode> countryValidation =
                validateCountries(sender.getCountryCode(), recipient.getCountryCode());
        if (countryValidation.isFailure()) {
            return Result.failure(countryValidation.getFailure());
        }

        final ShipmentServiceLevel serviceLevel = command.getServiceLevel() == null
                ? shipmentConfiguration.workflowSettings().defaultServiceLevel()
                : command.getServiceLevel();

        final Result<Void, ErrorCode> featureValidation = this.shipmentFeatureValidationService.validate(
                new ShipmentServiceProfile(sender.getCountryCode(), recipient.getCountryCode(), serviceLevel,
                        command.getShipmentPriority(), command.getPickupMethod(), command.getDeliveryMethod(),
                        command.getDeclaredValue()),
                shipmentConfiguration.features());
        if (featureValidation.isFailure()) {
            return Result.failure(featureValidation.getFailure());
        }

        final ShipmentMetrics shipmentMetrics = ShipmentMetrics.from(
                command.getDimensions(), command.getWeight(), command.getDeclaredValue());
        final Result<Void, String> limitationValidation = this.shipmentStateValidatorService
                .validateShipmentLimitations(shipmentConfiguration, shipmentMetrics);
        if (limitationValidation.isFailure()) {
            return Result.failure(ErrorCode.SHIPMENT_EXTENDED_LIMITATIONS);
        }

        final Result<DepartmentId, ErrorCode> targetDepartment =
                this.shipmentDepartmentResolutionService.resolveTargetDepartmentId(command, Address.from(recipient));
        if (targetDepartment.isFailure()) {
            return Result.failure(targetDepartment.getFailure());
        }

        final Result<DepartmentId, ErrorCode> originDepartment =
                this.shipmentDepartmentResolutionService.resolveOriginDepartmentId(command);
        if (originDepartment.isFailure()) {
            return Result.failure(originDepartment.getFailure());
        }

        return this.shipmentCreationService.create(new ShipmentCreation(command, sender, recipient,
                originDepartment.getSuccess(), targetDepartment.getSuccess(), serviceLevel, shipmentConfiguration));
    }

    @Override
    @Transactional
    public void processShipmentDelivery(final ShipmentDeliveryCommand command) {
        final DeliveryStatus deliveryStatus = command.getDeliveryStatus();
        final Shipment shipment = find(command.getShipmentId());

        this.shipmentDeliveryStrategyResolver.resolve(deliveryStatus)
                .process(shipment)
                .ifPresent(event -> {
                    this.shipmentRepository.createOrUpdate(shipment);
                    this.domainEventPublisher.publish(event);
                });
    }

    @Override
    @Transactional
    public ShipmentRejectionResult rejectShipment(final ShipmentDeliveryCommand command) {
        processShipmentDelivery(command);
        final Shipment shipment = find(command.getShipmentId());
        final ShipmentId relatedShipmentId = shipment.getShipmentRelatedId();
        if (relatedShipmentId == null) {
            return new ShipmentRejectionResult(shipment.getShipmentId(), shipment.getShipmentId(),
                    shipment.getTrackingNumber());
        }
        return new ShipmentRejectionResult(shipment.getShipmentId(), relatedShipmentId,
                loadTrackingNumbers(List.of(relatedShipmentId)).get(relatedShipmentId));
    }

    @Override
    @Transactional
    public void cancel(final ShipmentId shipmentId) {
        final ShipmentWorkflowSettings settings = currentConfiguration().workflowSettings();
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.cancel(settings, LocalDateTime.now());
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentCanceled(previousSnapshot, shipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public void markLost(final ShipmentId shipmentId) {
        changeShipmentStatusTo(new ShipmentStatusRequest(shipmentId, ShipmentStatus.LOST));
    }

    @Override
    @Transactional
    public void markAsPaid(final PriceQuoteId priceQuoteId) {
        this.shipmentPaymentService.markAsPaid(priceQuoteId);
    }

    @Override
    @Transactional
    public void cancelForExpiredPayment(final PriceQuoteId priceQuoteId) {
        this.shipmentPaymentService.cancelForExpiredPayment(priceQuoteId);
    }

    @Override
    @Transactional
    public void returnAfterIncident(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.returnAfterIncident(ShipmentId.nextId());
        if (previousSnapshot.shipmentStatus() == shipment.getShipmentStatus()) {
            return;
        }
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentReturned(shipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public void cancelAfterIncident(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.cancelAfterIncident(LocalDateTime.now());
        if (previousSnapshot.shipmentStatus() == shipment.getShipmentStatus()) {
            return;
        }
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentCanceled(previousSnapshot, shipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public void repackAfterIncident(final ShipmentId shipmentId, final PackagingType packagingType, final Weight weight,
                                    final Dimensions dimensions) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.repack(packagingType, weight, dimensions);
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentChanged(previousSnapshot, shipment.snapshot(), Instant.now()));
    }

    @Override
    public void changePersonTo(final Party party, final PersonType personType, final ShipmentId shipmentId) {
        if (personType == PersonType.SENDER) {
            this.shipmentAddressChangeService.changeSender(shipmentId,
                    assignCountryOrThrow(party, ErrorCode.SENDER_POSTAL_CODE_NOT_FOUND));
        } else if (personType == PersonType.RECIPIENT) {
            final Party recipient = assignCountryOrThrow(party, ErrorCode.RECIPIENT_POSTAL_CODE_NOT_FOUND);
            final Shipment shipment = find(shipmentId);
            final DepartmentId destinationDepartmentId = this.shipmentDepartmentResolutionService
                    .resolveChangedDestinationDepartmentId(shipment, recipient).orElse(null);
            this.shipmentAddressChangeService.changeRecipient(shipment, recipient, destinationDepartmentId);
        }
    }

    @Override
    @Transactional
    public void changeShipmentTypeTo(final ChangeShipmentTypeRequest request) {
        final Shipment shipment = find(request.shipmentId());

        if (shipment.getShipmentType() == request.shipmentType()) {
            throw new ShipmentRequestRejectedException(ErrorCode.SHIPMENT_TYPE_UNCHANGED);
        }

        final Result<Void, String> stateValidation = this.shipmentStateValidatorService.validateShipmentState(shipment);
        if (stateValidation.isFailure()) {
            throw new ShipmentRequestRejectedException(ErrorCode.SHIPMENT_STATE_NOT_ALLOWED, stateValidation.getFailure());
        }

        if (request.shipmentType() == ShipmentType.CHILD) {
            final ShipmentId parentShipmentId = ShipmentId.nextId();
            final OperatorShipmentConfiguration shipmentConfiguration = currentConfiguration();
            final DepartmentId parentDestinationDepartmentId = this.shipmentDepartmentResolutionService
                    .resolveSameRouteDestinationDepartmentId(shipment.getShipmentId(),
                            Address.from(shipment.getRecipient()));
            final TrackingNumber trackingNumber = this.trackingNumberGenerationService.generate(
                    shipmentConfiguration.trackingNumberRule(), parentShipmentId, parentDestinationDepartmentId);
            final Shipment parentShipment = this.shipmentFactory.createSplitParent(shipment, parentShipmentId,
                    trackingNumber, shipmentConfiguration.workflowSettings().defaultStatus());
            changeShipmentTypeTo(request.shipmentId(), ShipmentType.CHILD, parentShipmentId);
            this.shipmentRepository.createOrUpdate(parentShipment);
            this.domainEventPublisher.publish(new ShipmentCreated(parentShipment.snapshot(),
                    parentDestinationDepartmentId, Instant.now()));
        } else {
            changeShipmentTypeTo(request.shipmentId(), ShipmentType.PARENT, null);
            lockShipment(shipment.getShipmentRelatedId());
        }
    }

    @Override
    @Transactional
    public void changeShipmentTypeTo(final ShipmentId shipmentId,
                                     final ShipmentType shipmentType,
                                     final ShipmentId relatedShipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        if (shipmentType == ShipmentType.CHILD) {
            shipment.changeToChildShipment(relatedShipmentId);
        } else {
            shipment.changeToParentShipment();
        }
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentTypeChanged(previousSnapshot, shipment.snapshot(),
                Instant.now()));
    }

    @Override
    @Transactional
    public void changeShipmentStatusTo(final ShipmentStatusRequest request) {
        final Shipment shipment = find(request.shipmentId());
        final ShipmentEvent event = this.shipmentStatusChangeStrategyResolver
                .resolve(request.shipmentStatus())
                .process(shipment);
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(event);
    }

    @Override
    @Transactional
    public void markDelivered(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        if (shipment.isFullyDelivered()) {
            return;
        }
        changeShipmentStatusTo(new ShipmentStatusRequest(shipmentId, ShipmentStatus.DELIVERY));
    }

    @Override
    public Optional<DepartmentId> resolveDerivedDestinationDepartment(final ShipmentId derivedShipmentId) {
        final Shipment derivedShipment = find(derivedShipmentId);
        final Address derivedRecipientAddress = Address.from(derivedShipment.getRecipient());
        return this.shipmentRepository.findSourceShipment(derivedShipment)
                .map(source -> source.getShipmentStatus() == ShipmentStatus.RETURN
                        ? this.shipmentDepartmentResolutionService.resolveReversedRouteDestinationDepartmentId(
                                source.getShipmentId(), derivedRecipientAddress)
                        : this.shipmentDepartmentResolutionService.resolveSameRouteDestinationDepartmentId(
                                source.getShipmentId(), derivedRecipientAddress));
    }

    @Override
    public Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId) {
        return this.shipmentDepartmentResolutionService.resolveCourierDestinationDepartmentId(
                Address.from(find(shipmentId).getRecipient()));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<ShipmentId, TrackingNumber> loadTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        return this.shipmentRepository.findAllByIds(shipmentIds).stream()
                .collect(Collectors.toMap(Shipment::getShipmentId, Shipment::getTrackingNumber,
                        (first, second) -> first));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<TrackingNumber, ShipmentId> loadShipmentIds(final Collection<TrackingNumber> trackingNumbers) {
        return this.shipmentRepository.findAllByTrackingNumbers(trackingNumbers).stream()
                .collect(Collectors.toMap(Shipment::getTrackingNumber, Shipment::getShipmentId,
                        (first, second) -> first));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<ShipmentId, String> loadRecipientPostalCodes(final Collection<ShipmentId> shipmentIds) {
        return this.shipmentRepository.findAllByIds(shipmentIds).stream()
                .filter(shipment -> shipment.getRecipient() != null && shipment.getRecipient().getPostalCode() != null)
                .collect(Collectors.toMap(Shipment::getShipmentId, shipment -> shipment.getRecipient().getPostalCode(),
                        (first, second) -> first));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<ShipmentId> loadCanceledShipmentIds(final Collection<ShipmentId> shipmentIds) {
        return this.shipmentRepository.findAllByIds(shipmentIds).stream()
                .filter(shipment -> shipment.getShipmentStatus() == ShipmentStatus.CANCELED)
                .map(Shipment::getShipmentId)
                .collect(Collectors.toSet());
    }

    @Override
    public ShipmentResult loadShipment(final ShipmentId shipmentId) {
        return this.shipmentResultFactory.createWithDeliveryDetails(find(shipmentId));
    }

    @Override
    public ShipmentResult loadShipment(final TrackingNumber trackingNumber) {
        return this.shipmentResultFactory.createWithDeliveryDetails(find(trackingNumber));
    }

    @Override
    public ShipmentId findShipmentId(final TrackingNumber trackingNumber) {
        return find(trackingNumber).getShipmentId();
    }

    @Override
    public ShipmentRouteLog loadShipmentWithRouteLog(final ShipmentId shipmentId) {
        return this.shipmentResultFactory.createControlCenter(find(shipmentId));
    }

    @Override
    public ShipmentRouteLog loadShipmentWithRouteLog(final TrackingNumber trackingNumber) {
        return this.shipmentResultFactory.createControlCenter(find(trackingNumber));
    }

    @Override
    public Optional<OperatorId> findOperator(final TrackingNumber trackingNumber) {
        return this.shipmentRepository.findOperatorIdByTrackingNumber(trackingNumber);
    }

    @Override
    public Optional<ShipmentResult> findSourceShipment(final ShipmentId shipmentId) {
        return this.shipmentRepository.findAllByIds(List.of(shipmentId)).stream()
                .findFirst()
                .flatMap(this.shipmentRepository::findSourceShipment)
                .map(Shipment::snapshot)
                .map(ShipmentResult::new);
    }

    @Override
    public Optional<ShipmentResult> findByPriceQuote(final PriceQuoteId priceQuoteId) {
        return this.shipmentRepository.findByPriceQuoteId(priceQuoteId)
                .map(Shipment::snapshot)
                .map(ShipmentResult::new);
    }

    @Override
    public ShipmentRerouteResult loadShipmentForReroute(final TrackingNumber trackingNumber) {
        final Shipment shipment = find(trackingNumber);
        return new ShipmentRerouteResult(shipment.snapshot(), shipment.canBeRerouted());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ShipmentReturnRequestResult> findForReturnRequest(final TrackingNumber trackingNumber) {
        return this.shipmentRepository.findAllByTrackingNumbers(List.of(trackingNumber)).stream()
                .findFirst()
                .flatMap(shipment -> this.shipmentDepartmentResolutionService
                        .resolveCourierDestinationDepartmentId(Address.from(shipment.getRecipient()))
                        .map(departmentId -> new ShipmentReturnRequestResult(shipment.snapshot(), departmentId)));
    }

    @Override
    public ShipmentRerouteResult reroute(final ShipmentRerouteCommand command) {
        final Party sender = assignCountryOrThrow(command.sender(), ErrorCode.SENDER_POSTAL_CODE_NOT_FOUND);
        final Party recipient = assignCountryOrThrow(command.recipient(), ErrorCode.RECIPIENT_POSTAL_CODE_NOT_FOUND);

        final Result<Void, ErrorCode> addressValidation = this.addressValidationService
                .validateAddresses(Address.from(sender), Address.from(recipient), null);
        if (addressValidation.isFailure()) {
            throw new ShipmentRequestRejectedException(addressValidation.getFailure());
        }

        final Result<Void, ErrorCode> countryValidation =
                validateCountries(sender.getCountryCode(), recipient.getCountryCode());
        if (countryValidation.isFailure()) {
            throw new ShipmentRequestRejectedException(countryValidation.getFailure());
        }

        final Result<Void, ErrorCode> featureValidation = this.shipmentFeatureValidationService.validate(
                new ShipmentServiceProfile(sender.getCountryCode(), recipient.getCountryCode(), null, null, null,
                        null, null),
                currentConfiguration().features());
        if (featureValidation.isFailure()) {
            throw new ShipmentRequestRejectedException(featureValidation.getFailure());
        }

        final Shipment shipment = find(command.trackingNumber());
        final DepartmentId destinationDepartmentId = this.shipmentDepartmentResolutionService
                .resolveChangedDestinationDepartmentId(shipment, recipient).orElse(null);
        return this.shipmentAddressChangeService.reroute(shipment, sender, recipient, destinationDepartmentId);
    }

    @Override
    @Transactional
    public ShipmentResult collectShipment(final TrackingNumber trackingNumber) {
        final Shipment shipment = find(trackingNumber);
        shipment.notifyShipmentCollected();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentCollected(shipment.snapshot(), Instant.now()));
        return this.shipmentResultFactory.create(shipment);
    }

    @Override
    @Transactional
    public ShipmentResult acceptShipmentInDepartment(final TrackingNumber trackingNumber) {
        final Shipment shipment = find(trackingNumber);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.acceptInDepartment();
        this.shipmentRepository.createOrUpdate(shipment);
        publishStatusChanged(previousSnapshot, shipment);
        return this.shipmentResultFactory.create(shipment);
    }

    @Override
    @Transactional
    public ShipmentResult sendShipmentOutForDelivery(final TrackingNumber trackingNumber) {
        final Shipment shipment = find(trackingNumber);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.sendOutForDelivery();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentSentOutForDelivery(previousSnapshot, shipment.snapshot(),
                Instant.now()));
        return this.shipmentResultFactory.create(shipment);
    }

    @Override
    @Transactional
    public ShipmentResult handOverShipment(final ShipmentHandoverCommand command) {
        final Shipment shipment = find(command.trackingNumber());
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.handOver();
        if (previousSnapshot.shipmentStatus() == shipment.getShipmentStatus()) {
            return this.shipmentResultFactory.create(shipment);
        }
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentHandedOver(previousSnapshot, shipment.snapshot(),
                command.signatureId(), Instant.now()));
        return this.shipmentResultFactory.create(shipment);
    }

    @Override
    @Transactional
    public ShipmentResult loadShipmentOnPallet(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        shipment.notifyShipmentLoadedOnPallet();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentSent(shipment.snapshot(), Instant.now()));
        return this.shipmentResultFactory.create(shipment);
    }

    @Override
    @Transactional
    public ShipmentResult revertShipmentLoadingFromPallet(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentWorkflowSettings workflowSettings = currentConfiguration().workflowSettings();
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.revertLoadingFromPallet(workflowSettings);
        this.shipmentRepository.createOrUpdate(shipment);
        publishStatusChanged(previousSnapshot, shipment);
        return this.shipmentResultFactory.create(shipment);
    }

    @Override
    @Transactional
    public ShipmentResult unloadShipmentFromPallet(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.unloadFromPallet();
        this.shipmentRepository.createOrUpdate(shipment);
        publishStatusChanged(previousSnapshot, shipment);
        return this.shipmentResultFactory.create(shipment);
    }

    @Override
    public boolean existsShipment(final ShipmentId shipmentId) {
        return this.shipmentRepository.exists(shipmentId);
    }

    @Override
    @Transactional
    public void lockShipment(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        shipment.lockShipment();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentLocked(shipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public void redirectShipmentToSender(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentId redirectedShipmentId = shipment.getShipmentRelatedId();
        final OperatorShipmentConfiguration shipmentConfiguration = currentConfiguration();
        final DepartmentId destinationDepartmentId = this.shipmentDepartmentResolutionService
                .resolveSameRouteDestinationDepartmentId(shipment.getShipmentId(),
                        Address.from(shipment.getSender()));
        final TrackingNumber trackingNumber = this.trackingNumberGenerationService.generate(
                shipmentConfiguration.workflowSettings(), shipmentConfiguration.trackingNumberRule(),
                redirectedShipmentId, destinationDepartmentId);
        final Shipment redirectedShipment = shipment.redirectToSender(trackingNumber, ExternalId.randomUUID(),
                shipmentConfiguration.workflowSettings());
        this.shipmentRepository.createOrUpdate(redirectedShipment);
        this.domainEventPublisher.publish(new ShipmentCreated(redirectedShipment.snapshot(), destinationDepartmentId,
                Instant.now()));
    }

    @Override
    @Transactional
    public void markReturned(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        shipment.notifyShipmentReturned(ShipmentId.nextId());
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentReturned(shipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public ShipmentReturnResult returnShipment(final ShipmentId shipmentId, final ShipmentId returnShipmentId) {
        final Shipment returnShipment = find(returnShipmentId);
        final ShipmentSnapshot previousReturnSnapshot = returnShipment.snapshot();
        returnShipment.notifyShipmentCollected();
        this.shipmentRepository.createOrUpdate(returnShipment);
        publishStatusChanged(previousReturnSnapshot, returnShipment);
        markReturned(shipmentId, returnShipmentId);
        return new ShipmentReturnResult(shipmentId, returnShipmentId,
                loadTrackingNumbers(List.of(returnShipmentId)).get(returnShipmentId));
    }

    @Override
    @Transactional
    public void markReturned(final ShipmentId shipmentId, final ShipmentId returnShipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.notifyShipmentReturned(returnShipmentId);
        this.shipmentRepository.createOrUpdate(shipment);
        publishStatusChanged(previousSnapshot, shipment);
    }

    @Override
    @Transactional
    public ShipmentId createReturnShipmentDraft(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentId returnShipmentId = ShipmentId.nextId();
        final OperatorShipmentConfiguration shipmentConfiguration = currentConfiguration();
        final DepartmentId destinationDepartmentId = this.shipmentDepartmentResolutionService
                .resolveReversedRouteDestinationDepartmentId(shipment.getShipmentId(),
                        Address.from(shipment.getSender()));
        final TrackingNumber trackingNumber = this.trackingNumberGenerationService.generate(
                shipmentConfiguration.workflowSettings(), shipmentConfiguration.trackingNumberRule(),
                returnShipmentId, destinationDepartmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        final Shipment returnShipment = shipment.prepareReturnShipmentDraft(returnShipmentId, trackingNumber,
                shipmentConfiguration.workflowSettings(), ExternalId.randomUUID());
        this.shipmentRepository.createOrUpdate(returnShipment);
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentCreated(returnShipment.snapshot(), destinationDepartmentId,
                Instant.now()));
        this.domainEventPublisher.publish(new ShipmentTypeChanged(previousSnapshot, shipment.snapshot(),
                Instant.now()));
        return returnShipmentId;
    }

    @Override
    @Transactional
    public void restoreAfterReturnCancellation(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.notifyShipmentReturnCanceled();
        this.shipmentRepository.createOrUpdate(shipment);
        publishStatusChanged(previousSnapshot, shipment);
    }

    @Override
    @Transactional
    public void notifyShipmentReturnCompleted(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        shipment.notifyShipmentReturnCompleted();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentReturnedCompleted(shipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public void notifyShipmentReturnCanceled(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.markAsCanceledWithoutPolicy();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentCanceled(previousSnapshot, shipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public void returnToSender(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentId returnedShipmentId = shipment.getShipmentRelatedId();
        final OperatorShipmentConfiguration shipmentConfiguration = currentConfiguration();
        final DepartmentId destinationDepartmentId = this.shipmentDepartmentResolutionService
                .resolveReversedRouteDestinationDepartmentId(shipment.getShipmentId(),
                        Address.from(shipment.getSender()));
        final TrackingNumber trackingNumber = this.trackingNumberGenerationService.generate(
                shipmentConfiguration.workflowSettings(), shipmentConfiguration.trackingNumberRule(),
                returnedShipmentId, destinationDepartmentId);
        final Shipment returnedShipment = shipment.returnToSender(trackingNumber,
                shipmentConfiguration.workflowSettings(), ExternalId.randomUUID());
        this.shipmentRepository.createOrUpdate(returnedShipment);
        this.domainEventPublisher.publish(new ShipmentCreated(returnedShipment.snapshot(), destinationDepartmentId,
                Instant.now()));
    }

    @Override
    public boolean hasAnyShipment() {
        return this.shipmentRepository.existsAny();
    }

    @Override
    public boolean isOperatorActive(final OperatorId operatorId) {
        return this.operatorServicePort.isActive(operatorId);
    }

    @Override
    public ShipmentOwnerContext findContext(final TrackingNumber trackingNumber) {
        return this.shipmentRepository.findContext(trackingNumber);
    }

    private Shipment find(final ShipmentId shipmentId) {
        return this.shipmentRepository.findById(shipmentId);
    }

    private Shipment find(final TrackingNumber trackingNumber) {
        return this.shipmentRepository.findByTrackingNumber(trackingNumber);
    }

    private OperatorShipmentConfiguration currentConfiguration() {
        return this.shipmentConfigurationPort.getCurrentOperatorShipmentConfiguration();
    }

    private void publishStatusChanged(final ShipmentSnapshot previousSnapshot, final Shipment shipment) {
        this.domainEventPublisher.publish(new ShipmentStatusChanged(previousSnapshot, shipment.snapshot(),
                Instant.now()));
    }

    private Result<Party, ErrorCode> assignCountry(final Party party, final ErrorCode postalCodeNotFound) {
        return this.postalCodeServicePort.findCountryCode(party.getPostalCode(), party.getCity())
                .map(countryCode -> Result.<Party, ErrorCode>success(party.withCountryCode(countryCode)))
                .orElseGet(() -> Result.failure(postalCodeNotFound));
    }

    private Party assignCountryOrThrow(final Party party, final ErrorCode postalCodeNotFound) {
        final Result<Party, ErrorCode> partyWithCountry = assignCountry(party, postalCodeNotFound);
        if (partyWithCountry.isFailure()) {
            throw new ShipmentRequestRejectedException(partyWithCountry.getFailure());
        }
        return partyWithCountry.getSuccess();
    }

    private Result<Void, ErrorCode> validateCountries(
            final CountryCode senderCountryCode, final CountryCode recipientCountryCode) {

        if (!this.departmentCountryAvailabilityService.isCountryAvailable(senderCountryCode)) {
            return Result.failure(ErrorCode.ORIGIN_DEPARTMENT_NOT_AVAILABLE);
        }

        if (!this.departmentCountryAvailabilityService.isCountryAvailable(recipientCountryCode)) {
            return Result.failure(ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE);
        }

        return Result.success();
    }
}
