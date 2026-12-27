package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.commonassets.identificator.*;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.logisticsdelivery.application.port.primary.command.*;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryRelation;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsdelivery.application.port.secondary.SignatureRepository;
import com.warehouse.logisticsdelivery.application.service.*;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.event.*;
import com.warehouse.logisticsdelivery.domain.exception.DestinationDepartmentNotResolvedException;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.model.Signature;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryTarget;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

public class DeliveryPortImpl implements DeliveryPort {

    private static final Logger log = LoggerFactory.getLogger(DeliveryPortImpl.class);

    private final DeliveryRepository deliveryRepository;

    private final ShipmentServicePort shipmentServicePort;

    private final TenantContextProvider tenantContextProvider;

    private final SignatureRepository signatureRepository;

    private final DeliveryFinder deliveryFinder;

    private final DeliveryChangeService deliveryChangeService;

    private final DeliveryRelationResolver deliveryRelationResolver;

    private final DeliveryCompletionService deliveryCompletionService;

    private final PalletDeliveryService palletDeliveryService;

    public DeliveryPortImpl(final DeliveryRepository deliveryRepository,
                            final ShipmentServicePort shipmentServicePort,
                            final TenantContextProvider tenantContextProvider,
                            final SignatureRepository signatureRepository,
                            final DeliveryFinder deliveryFinder,
                            final DeliveryChangeService deliveryChangeService,
                            final DeliveryRelationResolver deliveryRelationResolver,
                            final DeliveryCompletionService deliveryCompletionService,
                            final PalletDeliveryService palletDeliveryService) {
        this.deliveryRepository = deliveryRepository;
        this.shipmentServicePort = shipmentServicePort;
        this.tenantContextProvider = tenantContextProvider;
        this.signatureRepository = signatureRepository;
        this.deliveryFinder = deliveryFinder;
        this.deliveryChangeService = deliveryChangeService;
        this.deliveryRelationResolver = deliveryRelationResolver;
        this.deliveryCompletionService = deliveryCompletionService;
        this.palletDeliveryService = palletDeliveryService;
    }

    @Override
    @Transactional
    public void createDelivery(final CreateDeliveryCommand command) {
        final DeliveryTarget target = DeliveryTarget.shipment(command.shipmentId());
        this.deliveryFinder.ensureDoesNotExist(target);
        this.deliveryChangeService.save(new Delivery(target, command.shipmentId(), DeliveryType.OUTBOUND,
                command.originDepartmentId(), command.destinationDepartmentId(), command.pickupMethod(), command.method(),
                command.pickupPointId(), command.deliveryPickupPointId(), command.signatureId(),
                command.signatureRequired(), command.userId()), DeliveryCreated::new);
    }

    @Override
    @Transactional
    public void createDerivedDelivery(final CreateDerivedDeliveryCommand command) {
        if (this.deliveryFinder.hasCurrentDelivery(DeliveryTarget.shipment(command.shipmentId()))) {
            return;
        }
        this.shipmentServicePort.findSourceShipment(command.shipmentId()).ifPresentOrElse(
                sourceShipment -> this.deliveryChangeService.save(Delivery.derivedFrom(
                        this.deliveryFinder.getShipmentDelivery(sourceShipment.shipmentId()), command.shipmentId(),
                        sourceShipment.derivationType(), Optional.ofNullable(command.destinationDepartmentId())
                                .or(() -> this.shipmentServicePort.resolveDerivedDestinationDepartment(
                                        command.shipmentId()))
                                .orElse(null),
                        command.signatureRequired(), command.userId()),
                        DeliveryCreated::new),
                () -> log.info("Shipment {} is not linked to a source shipment yet, delivery will be derived once linked",
                        command.shipmentId().getValue()));
    }

    @Override
    @Transactional
    public void createPalletDelivery(final CreatePalletDeliveryCommand command) {
        final DeliveryTarget target = DeliveryTarget.pallet(command.palletId());
        final Delivery palletDelivery = this.deliveryFinder.findOutbound(target)
                .map(delivery -> this.palletDeliveryService.reopen(delivery, command.palletId(),
                        command.originDepartmentId(), command.destinationDepartmentId()))
                .orElseGet(() -> {
                    final Delivery delivery = Delivery.forPallet(target, command.originDepartmentId(),
                            command.destinationDepartmentId(), command.userId());
                    this.deliveryChangeService.save(delivery, DeliveryCreated::new);
                    log.info("Pallet delivery {} created for pallet {}", delivery.getDeliveryId().getId(),
                            command.palletId());
                    return delivery;
                });
        command.shipmentIds().forEach(shipmentId -> this.deliveryFinder.findActiveShipmentDelivery(shipmentId)
                .ifPresent(delivery -> {
                    delivery.replaceByPalletDelivery(palletDelivery.getDeliveryId(), command.userId());
                    this.deliveryChangeService.save(delivery, DeliveryCanceled::new);
                }));
    }

    @Override
    @Transactional
    public void revertPalletDelivery(final RevertPalletDeliveryCommand command) {
        this.deliveryFinder.findOutbound(DeliveryTarget.pallet(command.palletId()))
                .filter(Delivery::isActive)
                .ifPresent(palletDelivery -> {
                    this.deliveryChangeService.cancel(palletDelivery);
                    this.palletDeliveryService.continueReplacedDeliveries(palletDelivery, command.shipmentIds(),
                            replaced -> Delivery.continuedAfterPalletLoadingReverted(replaced, command.userId()));
                    log.info("Pallet delivery {} reverted for pallet {}", palletDelivery.getDeliveryId().getId(),
                            command.palletId());
                });
    }

    @Override
    @Transactional
    public void unloadPalletDelivery(final UnloadPalletDeliveryCommand command) {
        this.deliveryFinder.findOutbound(DeliveryTarget.pallet(command.palletId().value()))
                .filter(Delivery::isActive)
                .ifPresent(palletDelivery -> {
                    palletDelivery.complete(palletDelivery.getSupplierId(), command.userId(),
                            command.unloadDepartmentId());
                    this.deliveryChangeService.save(palletDelivery, DeliveryCompleted::new);
                    this.palletDeliveryService.continueReplacedDeliveries(palletDelivery, command.shipmentIds(),
                            replaced -> Delivery.continuedAfterPalletUnloading(replaced,
                                    command.unloadDepartmentId(), command.userId()));
                    log.info("Pallet delivery {} completed after unloading pallet {}",
                            palletDelivery.getDeliveryId().getId(), command.palletId().value());
                });
    }

    @Override
    @Transactional
    public void changePalletDeliveryRoute(final ChangePalletDeliveryRouteCommand command) {
        this.deliveryFinder.findOutbound(DeliveryTarget.pallet(command.palletId().value()))
                .filter(Delivery::isActive)
                .ifPresent(palletDelivery -> {
                    palletDelivery.changeDepartments(command.originDepartmentId(),
                            command.destinationDepartmentId());
                    this.deliveryChangeService.save(palletDelivery, DeliveryModified::new);
                    log.info("Pallet delivery {} route changed for pallet {}",
                            palletDelivery.getDeliveryId().getId(), command.palletId().value());
                });
    }

    @Override
    @Transactional
    public void completeDelivery(final CompleteDeliveryCommand command) {
        this.deliveryFinder.findActiveShipmentDelivery(command.shipmentId()).ifPresent(delivery -> {
            delivery.complete(command.supplierId(), command.userId(), command.departmentId());
            this.deliveryChangeService.save(delivery, DeliveryCompleted::new);
        });
    }

    @Override
    @Transactional
    public void sendDeliveryOut(final SendDeliveryOutCommand command) {
        this.deliveryFinder.findActiveShipmentDelivery(command.shipmentId()).ifPresent(delivery -> {
            delivery.sendOut(command.userId());
            this.deliveryChangeService.save(delivery, DeliveryModified::new);
        });
    }

    @Override
    @Transactional
    public void acceptDelivery(final AcceptDeliveryCommand command) {
        this.deliveryFinder.findActiveShipmentDelivery(command.shipmentId()).ifPresent(delivery -> {
            delivery.acceptAtDepartment(command.currentDepartmentId(), command.userId(), command.deliveringSupplierId());
            this.deliveryChangeService.save(delivery, DeliveryAccepted::new);
        });
    }

    @Override
    @Transactional
    public DeliverySnapshot recordAttempt(final RecordDeliveryAttemptCommand command) {
        final Delivery delivery = this.deliveryFinder.getCurrent(command.target(), command.type());
        delivery.recordAttempt(command.deliveryStatus(), command.userId(), command.supplierId(),
                command.departmentId(), command.vehicleId(), command.comment(), command.token());
        return this.deliveryChangeService.save(delivery, DeliveryAttemptRecorded::new);
    }

    @Override
    @Transactional
    public void changeDestinationDepartment(final ShipmentId shipmentId, final DepartmentId destinationDepartmentId) {
        this.deliveryFinder.findActiveShipmentDelivery(shipmentId).ifPresent(delivery -> {
            final DeliverySnapshot previousSnapshot = delivery.snapshot();
            delivery.changeDestinationDepartment(destinationDepartmentId);
            this.deliveryChangeService.saveChanged(delivery, previousSnapshot, DeliveryModified::new);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryRelation> findRelatedDeliveries(final DeliveryId deliveryId) {
        return this.deliveryRelationResolver.resolve(this.deliveryFinder.get(deliveryId));
    }

    @Override
    @Transactional
    public DeliverySnapshot assignSupplier(final AssignDeliverySupplierCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        delivery.assignSupplier(command.supplierId(), command.vehicleId());
        return this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public void collectShipmentDelivery(final ShipmentId shipmentId, final SupplierId supplierId,
                                        final VehicleId vehicleId) {
        final Delivery delivery = this.deliveryFinder.getActiveShipmentDelivery(shipmentId);
        delivery.collectBy(supplierId, vehicleId);
        this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot unassignSupplier(final DeliveryId deliveryId) {
        final Delivery delivery = this.deliveryFinder.get(deliveryId);
        final DeliverySnapshot previousSnapshot = delivery.snapshot();
        delivery.unassignSupplier();
        return this.deliveryChangeService.saveChanged(delivery, previousSnapshot, DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot changeRoute(final ChangeDeliveryRouteCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        delivery.changeRoute(command.originDepartmentId(), command.destinationDepartmentId(),
                command.pickupMethod(), command.pickupPointId(), command.deliveryPickupPointId());
        return this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot resolveDestinationDepartment(final DeliveryId deliveryId) {
        final Delivery delivery = this.deliveryFinder.get(deliveryId);
        final DepartmentId destinationDepartmentId = this.shipmentServicePort
                .resolveDestinationDepartment(delivery.getShipmentId())
                .orElseThrow(() -> new DestinationDepartmentNotResolvedException(
                        "Destination department of delivery " + deliveryId.getId() + " could not be resolved"));
        delivery.assignDestinationDepartment(destinationDepartmentId);
        return this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot changeConditions(final ChangeDeliveryConditionsCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        delivery.changeConditions(command.method(), command.signatureRequired(), command.instructions(),
                command.plannedAt());
        return this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot registerAttempt(final RegisterDeliveryAttemptCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        delivery.recordAttempt(command.deliveryStatus(), this.tenantContextProvider.currentUserId(),
                delivery.getSupplierId(), this.tenantContextProvider.currentDepartmentId(), delivery.getVehicleId(),
                command.comment(), null);
        return this.deliveryChangeService.save(delivery, DeliveryAttemptRecorded::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot finishDelivery(final DeliveryId deliveryId) {
        return this.deliveryCompletionService.finish(this.deliveryFinder.get(deliveryId), null, null);
    }

    @Override
    @Transactional
    public void registerRecipientSignature(final RegisterRecipientSignatureCommand command) {
        this.deliveryFinder.getShipmentDelivery(command.shipmentId()).ensureRecipientSignature(command.signed());
        if (command.signed()) {
            this.deliveryCompletionService.saveRecipientSignature(command.signatureId(), command.signerName(),
                    command.signature());
        }
    }

    @Override
    @Transactional
    public void completeHandedOverDelivery(final CompleteHandedOverDeliveryCommand command) {
        this.deliveryFinder.findActiveShipmentDelivery(command.shipmentId()).ifPresentOrElse(
                delivery -> this.deliveryCompletionService.finish(delivery, command.signatureId(),
                        command.handoverReceipt()),
                () -> log.info("Shipment {} was handed over but has no active delivery to complete",
                        command.shipmentId().getValue()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Signature> findSignature(final DeliveryId deliveryId) {
        return this.deliveryFinder.get(deliveryId).snapshot().deliverySteps().reversed().stream()
                .map(DeliveryStepSnapshot::signatureId)
                .filter(Objects::nonNull)
                .findFirst()
                .flatMap(this.signatureRepository::findById);
    }

    @Override
    @Transactional
    public DeliverySnapshot commentStep(final CommentDeliveryStepCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        delivery.commentStep(command.stepNumber(), command.comment());
        return this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot correctStepStatus(final CorrectDeliveryStepStatusCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        delivery.correctStepStatus(command.stepNumber(), command.deliveryStatus());
        return this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot attachStepSignature(final AttachDeliveryStepSignatureCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        delivery.attachStepSignature(command.stepNumber(), command.signatureId());
        return this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public DeliverySnapshot reassignStepCarrier(final ReassignDeliveryStepCarrierCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        delivery.reassignStepCarrier(command.stepNumber(), command.supplierId(), command.vehicleId());
        return this.deliveryChangeService.save(delivery, DeliveryModified::new);
    }

    @Override
    @Transactional
    public void cancelDelivery(final DeliveryId deliveryId) {
        final Delivery delivery = this.deliveryFinder.get(deliveryId);
        if (delivery.getStatus() != DeliveryLifecycleStatus.CANCELED) {
            this.deliveryChangeService.cancel(delivery);
        }
    }

    @Override
    @Transactional
    public void cancelShipmentDeliveries(final ShipmentId shipmentId) {
        this.deliveryRepository.findByTarget(DeliveryTarget.shipment(shipmentId)).stream()
                .filter(Delivery::isActive)
                .forEach(delivery -> {
                    this.deliveryChangeService.cancel(delivery);
                    log.info("Delivery {} canceled for shipment {}", delivery.getDeliveryId().getId(),
                            shipmentId.getValue());
                });
    }

    @Override
    public List<DeliverySnapshot> findRecentDeliveries(final int offset, final int limit) {
        return this.deliveryRepository.findRecent(offset, limit).stream().map(Delivery::snapshot).toList();
    }

    @Override
    public List<DeliverySnapshot> findDeliveriesByDepartment(final DepartmentId departmentId, final int offset,
                                                             final int limit) {
        return this.deliveryRepository.findByDepartment(departmentId, offset, limit).stream()
                .map(Delivery::snapshot)
                .toList();
    }

    @Override
    public List<DeliverySnapshot> findDeliveriesBySupplier(final SupplierId supplierId, final int offset,
                                                           final int limit) {
        return this.deliveryRepository.findBySupplier(supplierId, offset, limit).stream()
                .map(Delivery::snapshot)
                .toList();
    }

    @Override
    public List<DeliverySnapshot> findDeliveriesCollectedBy(final SupplierId supplierId, final int offset,
                                                            final int limit) {
        return this.deliveryRepository.findCollectedBy(supplierId, offset, limit).stream()
                .map(Delivery::snapshot)
                .toList();
    }

    @Override
    public DeliverySnapshot findDelivery(final DeliveryId deliveryId) {
        return this.deliveryFinder.get(deliveryId).snapshot();
    }

    @Override
    public DeliverySnapshot findDeliveryByShipmentId(final ShipmentId shipmentId) {
        return this.deliveryFinder.getShipmentDelivery(shipmentId).snapshot();
    }

    @Override
    public Optional<DeliverySnapshot> findActiveShipmentDelivery(final ShipmentId shipmentId) {
        return this.deliveryFinder.findActiveShipmentDelivery(shipmentId).map(Delivery::snapshot);
    }

    @Override
    public DeliverySnapshot findDeliveryByTrackingNumber(final TrackingNumber trackingNumber) {
        return this.deliveryFinder.getShipmentDelivery(this.shipmentServicePort.getShipmentId(trackingNumber)).snapshot();
    }

    @Override
    public DeliverySnapshot findDeliveryByPalletId(final String palletId) {
        return this.deliveryFinder.getPalletDelivery(palletId).snapshot();
    }

    @Override
    public Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        return this.shipmentServicePort.findTrackingNumbers(shipmentIds);
    }
}
