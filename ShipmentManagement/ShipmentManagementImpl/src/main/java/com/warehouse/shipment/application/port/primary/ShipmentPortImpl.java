package com.warehouse.shipment.application.port.primary;

import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.shipment.domain.enumeration.ShipmentDerivationType;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.shipment.application.port.primary.command.*;
import com.warehouse.shipment.application.port.primary.result.*;
import com.warehouse.shipment.application.port.secondary.Logger;
import com.warehouse.shipment.application.port.secondary.TenantServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentConfigurationPort;
import com.warehouse.shipment.application.port.secondary.ShipmentRepository;
import com.warehouse.shipment.application.service.*;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PersonType;
import com.warehouse.shipment.domain.event.*;
import com.warehouse.shipment.domain.event.ShipmentRejected;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFactory;
import com.warehouse.shipment.domain.service.AddressValidationService;
import com.warehouse.shipment.domain.service.ShipmentFeatureValidationService;
import com.warehouse.shipment.domain.vo.*;
import com.warehouse.shipment.domain.vo.conf.TenantShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ShipmentPortImpl implements ShipmentPort {

    private final ShipmentRepository shipmentRepository;
    private final Logger logger;
    private final ShipmentResultFactory shipmentResultFactory;
    private final TrackingNumberGenerationService trackingNumberGenerationService;
    private final ShipmentConfigurationPort shipmentConfigurationPort;
    private final DomainEventPublisher domainEventPublisher;
    private final ShipmentDepartmentResolutionService shipmentDepartmentResolutionService;
    private final AddressValidationService addressValidationService;
    private final ShipmentCountryService shipmentCountryService;
    private final TenantServicePort tenantServicePort;
    private final ShipmentCreationValidationService shipmentCreationValidationService;
    private final ShipmentCreationService shipmentCreationService;
    private final ShipmentAddressChangeService shipmentAddressChangeService;

    private final ShipmentPaymentService shipmentPaymentService;
    private final ShipmentFactory shipmentFactory;

    private final ShipmentFeatureValidationService shipmentFeatureValidationService;

    public ShipmentPortImpl(final ShipmentRepository shipmentRepository,
                            final Logger logger,
                            final ShipmentResultFactory shipmentResultFactory,
                            final TrackingNumberGenerationService trackingNumberGenerationService,
                            final ShipmentConfigurationPort shipmentConfigurationPort,
                            final DomainEventPublisher domainEventPublisher,
                            final ShipmentDepartmentResolutionService shipmentDepartmentResolutionService,
                            final AddressValidationService addressValidationService,
                            final ShipmentCountryService shipmentCountryService,
                            final TenantServicePort tenantServicePort,
                            final ShipmentCreationValidationService shipmentCreationValidationService,
                            final ShipmentCreationService shipmentCreationService,
                            final ShipmentAddressChangeService shipmentAddressChangeService,
                            final ShipmentPaymentService shipmentPaymentService,
                            final ShipmentFactory shipmentFactory,
                            final ShipmentFeatureValidationService shipmentFeatureValidationService) {
        this.shipmentRepository = shipmentRepository;
        this.shipmentFeatureValidationService = shipmentFeatureValidationService;
        this.logger = logger;
        this.shipmentResultFactory = shipmentResultFactory;
        this.trackingNumberGenerationService = trackingNumberGenerationService;
        this.shipmentConfigurationPort = shipmentConfigurationPort;
        this.domainEventPublisher = domainEventPublisher;
        this.shipmentDepartmentResolutionService = shipmentDepartmentResolutionService;
        this.addressValidationService = addressValidationService;
        this.shipmentCountryService = shipmentCountryService;
        this.tenantServicePort = tenantServicePort;
        this.shipmentCreationValidationService = shipmentCreationValidationService;
        this.shipmentCreationService = shipmentCreationService;
        this.shipmentAddressChangeService = shipmentAddressChangeService;
        this.shipmentPaymentService = shipmentPaymentService;
        this.shipmentFactory = shipmentFactory;
    }

    @Override
    public Result<ShipmentCreateResponse, ErrorCode> ship(final ShipmentCreateCommand command) {
        final TenantShipmentConfiguration shipmentConfiguration = currentConfiguration();

        final Result<ShipmentCandidate, ErrorCode> validation =
                this.shipmentCreationValidationService.validate(command, shipmentConfiguration);
        if (validation.isFailure()) {
            return Result.failure(validation.getFailure());
        }
        final ShipmentCandidate shipment = validation.getSuccess();

        final Result<DepartmentId, ErrorCode> targetDepartment =
                this.shipmentDepartmentResolutionService.resolveTargetDepartmentId(command,
                        Address.from(shipment.recipient()), shipmentConfiguration.validationRules());
        if (targetDepartment.isFailure()) {
            return Result.failure(targetDepartment.getFailure());
        }

        final Result<DepartmentId, ErrorCode> originDepartment =
                this.shipmentDepartmentResolutionService.resolveOriginDepartmentId(command);
        if (originDepartment.isFailure()) {
            return Result.failure(originDepartment.getFailure());
        }

        return this.shipmentCreationService.create(new ShipmentCreation(command, shipment.sender(),
                shipment.recipient(), originDepartment.getSuccess(), targetDepartment.getSuccess(),
                shipment.serviceLevel(), shipmentConfiguration));
    }

    @Override
    @Transactional
    public ShipmentRejectionResult rejectShipment(final ShipmentId shipmentId, final String rejectReason) {
        final Shipment shipment = find(shipmentId);
        final ShipmentId returnShipmentId = ShipmentId.nextId();
        shipment.returnAfterRejection(returnShipmentId);
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentRejected(shipment.snapshot(), rejectReason, Instant.now()));
        this.domainEventPublisher.publish(new ShipmentReturned(shipment.snapshot(), Instant.now()));
        return new ShipmentRejectionResult(shipmentId, returnShipmentId,
                loadTrackingNumbers(List.of(returnShipmentId)).get(returnShipmentId));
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
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.markAsLost();
        if (previousSnapshot.shipmentStatus() == shipment.getShipmentStatus()) {
            return;
        }
        this.shipmentRepository.createOrUpdate(shipment);
        publishStatusChanged(previousSnapshot, shipment);
    }

    @Override
    @Transactional
    public void reportException(final ShipmentId shipmentId, final ShipmentExceptionType exceptionType) {
        this.domainEventPublisher.publish(new ShipmentExceptionReported(find(shipmentId).snapshot(), exceptionType,
                Instant.now()));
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
                    this.shipmentCountryService.assignCountry(party, ErrorCode.SENDER_POSTAL_CODE_NOT_FOUND));
        } else if (personType == PersonType.RECIPIENT) {
            final Party recipient = this.shipmentCountryService.assignCountry(
                    party, ErrorCode.RECIPIENT_POSTAL_CODE_NOT_FOUND);
            final Shipment shipment = find(shipmentId);
            final DepartmentId destinationDepartmentId = this.shipmentDepartmentResolutionService
                    .resolveChangedDestinationDepartmentId(shipment, recipient).orElse(null);
            this.shipmentAddressChangeService.changeRecipient(shipment, recipient, destinationDepartmentId);
        }
    }

    @Override
    @Transactional
    public void markDelivered(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        if (shipment.isFullyDelivered()) {
            return;
        }
        shipment.markAsDelivered();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentDelivered(shipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public void markReturnShipmentDelivered(final ShipmentId returnShipmentId) {
        final Shipment returnShipment = find(returnShipmentId);
        if (returnShipment.isFullyDelivered()) {
            return;
        }
        returnShipment.markReturnShipmentAsDelivered();
        this.shipmentRepository.createOrUpdate(returnShipment);
        this.domainEventPublisher.publish(new ShipmentDelivered(returnShipment.snapshot(), Instant.now()));
    }

    @Override
    @Transactional
    public void markDelivered(final ShipmentId shipmentId, final HandoverReceipt handoverReceipt) {
        final Shipment shipment = find(shipmentId);
        if (shipment.isFullyDelivered()) {
            return;
        }
        shipment.markAsDelivered();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentDelivered(shipment.snapshot(), handoverReceipt, Instant.now()));
    }

    @Override
    public Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId) {
        return this.shipmentDepartmentResolutionService.resolveCourierDestinationDepartmentId(
                Address.from(find(shipmentId).getRecipient()));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<ShipmentId, TrackingNumber> loadTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        return this.shipmentRepository.findTrackingNumbers(shipmentIds);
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
        return this.shipmentResultFactory.createDetails(find(shipmentId));
    }

    @Override
    public ShipmentRouteLog loadShipmentWithRouteLog(final TrackingNumber trackingNumber) {
        return this.shipmentResultFactory.createDetails(find(trackingNumber));
    }

    @Override
    public Optional<TenantId> findTenant(final TrackingNumber trackingNumber) {
        return this.shipmentRepository.findTenantIdByTrackingNumber(trackingNumber);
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
                        .resolveDeliveryDepartmentId(shipment.getShipmentId())
                        .map(departmentId -> new ShipmentReturnRequestResult(shipment.snapshot(), departmentId)));
    }

    @Override
    public ShipmentRerouteResult reroute(final ShipmentRerouteCommand command) {
        final Party sender = this.shipmentCountryService.assignCountry(
                command.sender(), ErrorCode.SENDER_POSTAL_CODE_NOT_FOUND);
        final Party recipient = this.shipmentCountryService.assignCountry(
                command.recipient(), ErrorCode.RECIPIENT_POSTAL_CODE_NOT_FOUND);

        final Result<Void, ErrorCode> addressValidation = this.addressValidationService
                .validateAddresses(Address.from(sender), Address.from(recipient), null);
        if (addressValidation.isFailure()) {
            throw new ShipmentRequestRejectedException(addressValidation.getFailure());
        }

        this.shipmentCountryService.checkAvailability(sender.getCountryCode(), recipient.getCountryCode());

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
    public ShipmentResult acceptShipmentInDepartment(final TrackingNumber trackingNumber, final SupplierId supplierId,
                                                     final VehicleId vehicleId) {
        final Shipment shipment = find(trackingNumber);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.acceptInDepartment();
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentAcceptedInDepartment(previousSnapshot, shipment.snapshot(),
                supplierId, vehicleId, Instant.now()));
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
                command.signatureId(), command.handoverReceipt(), Instant.now()));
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
    public void redirectShipmentToSender(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentId redirectedShipmentId = shipment.getShipmentRelatedId();
        final TenantShipmentConfiguration shipmentConfiguration = currentConfiguration();
        final TrackingNumber trackingNumber = this.trackingNumberGenerationService.generate(
                shipmentConfiguration.workflowSettings(), shipmentConfiguration.trackingNumberRule(),
                redirectedShipmentId, null);
        final Shipment redirectedShipment = shipment.redirectToSender(trackingNumber, ExternalId.randomUUID(),
                shipmentConfiguration.workflowSettings());
        this.shipmentRepository.createOrUpdate(redirectedShipment);
        this.domainEventPublisher.publish(new ShipmentCreated(redirectedShipment.snapshot(),
                new ShipmentDerivation(shipment.getShipmentId(), ShipmentDerivationType.REDIRECT), Instant.now()));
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
        final TenantShipmentConfiguration shipmentConfiguration = currentConfiguration();
        final TrackingNumber trackingNumber = this.trackingNumberGenerationService.generate(
                shipmentConfiguration.workflowSettings(), shipmentConfiguration.trackingNumberRule(),
                returnShipmentId,
                this.shipmentDepartmentResolutionService.resolveReturnDestinationDepartmentId(shipmentId).orElse(null));
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        final Shipment returnShipment = shipment.prepareReturnShipmentDraft(returnShipmentId, trackingNumber,
                shipmentConfiguration.workflowSettings(), ExternalId.randomUUID());
        this.shipmentRepository.createOrUpdate(returnShipment);
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentCreated(returnShipment.snapshot(),
                new ShipmentDerivation(shipment.getShipmentId(), ShipmentDerivationType.RETURN), Instant.now()));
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
        this.domainEventPublisher.publish(new ShipmentReturnCanceled(previousSnapshot, shipment.snapshot(),
                Instant.now()));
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
        final TenantShipmentConfiguration shipmentConfiguration = currentConfiguration();
        final TrackingNumber trackingNumber = this.trackingNumberGenerationService.generate(
                shipmentConfiguration.workflowSettings(), shipmentConfiguration.trackingNumberRule(),
                returnedShipmentId,
                this.shipmentDepartmentResolutionService.resolveReturnDestinationDepartmentId(shipmentId).orElse(null));
        final Shipment returnedShipment = shipment.returnToSender(trackingNumber,
                shipmentConfiguration.workflowSettings(), ExternalId.randomUUID());
        this.shipmentRepository.createOrUpdate(returnedShipment);
        this.domainEventPublisher.publish(new ShipmentCreated(returnedShipment.snapshot(),
                new ShipmentDerivation(shipment.getShipmentId(), ShipmentDerivationType.RETURN), Instant.now()));
    }

    @Override
    public boolean hasAnyShipment() {
        return this.shipmentRepository.existsAny();
    }

    @Override
    public boolean isTenantActive(final TenantId tenantId) {
        return this.tenantServicePort.isActive(tenantId);
    }

    @Override
    public ShipmentOwnerContext findContext(final TrackingNumber trackingNumber) {
        return this.shipmentRepository.findContext(trackingNumber);
    }

    @Override
    @Transactional
    public void notifyIncidentOpened(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.notifyIncidentOpened();
        if (previousSnapshot.incidentOpen() == shipment.isIncidentOpen()) {
            return;
        }
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentIncidentOpened(previousSnapshot, shipment.snapshot(),
                Instant.now()));
    }

    @Override
    @Transactional
    public void notifyIncidentClosed(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.notifyIncidentClosed();
        if (previousSnapshot.incidentOpen() == shipment.isIncidentOpen()) {
            return;
        }
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentIncidentClosed(previousSnapshot, shipment.snapshot(),
                Instant.now()));
    }

    @Override
    @Transactional
    public void notifyAcceptedAfterFound(final ShipmentId shipmentId) {
        final Shipment shipment = find(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.acceptAfterFound();
        if (previousSnapshot.shipmentStatus() == shipment.getShipmentStatus()) {
            return;
        }
        this.shipmentRepository.createOrUpdate(shipment);
        publishStatusChanged(previousSnapshot, shipment);
    }

    private Shipment find(final ShipmentId shipmentId) {
        return this.shipmentRepository.findById(shipmentId);
    }

    private Shipment find(final TrackingNumber trackingNumber) {
        return this.shipmentRepository.findByTrackingNumber(trackingNumber);
    }

    private TenantShipmentConfiguration currentConfiguration() {
        return this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration();
    }

    private void publishStatusChanged(final ShipmentSnapshot previousSnapshot, final Shipment shipment) {
        this.domainEventPublisher.publish(new ShipmentStatusChanged(previousSnapshot, shipment.snapshot(),
                Instant.now()));
    }
}
