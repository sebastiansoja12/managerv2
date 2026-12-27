package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.commonassets.identificator.*;
import com.warehouse.logisticsdelivery.application.port.primary.command.*;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryRelation;
import com.warehouse.logisticsdelivery.domain.model.Signature;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DeliveryPort {

    void createDelivery(final CreateDeliveryCommand command);

    void createDerivedDelivery(final CreateDerivedDeliveryCommand command);

    void createPalletDelivery(final CreatePalletDeliveryCommand command);

    void revertPalletDelivery(final RevertPalletDeliveryCommand command);

    void unloadPalletDelivery(final UnloadPalletDeliveryCommand command);

    void changePalletDeliveryRoute(final ChangePalletDeliveryRouteCommand command);

    void completeDelivery(final CompleteDeliveryCommand command);

    void acceptDelivery(final AcceptDeliveryCommand acceptDeliveryCommand);

    void sendDeliveryOut(final SendDeliveryOutCommand sendDeliveryOutCommand);

    DeliverySnapshot recordAttempt(final RecordDeliveryAttemptCommand command);

    void changeDestinationDepartment(final ShipmentId shipmentId, final DepartmentId destinationDepartmentId);

    DeliverySnapshot resolveDestinationDepartment(final DeliveryId deliveryId);

    List<DeliveryRelation> findRelatedDeliveries(final DeliveryId deliveryId);

    DeliverySnapshot assignSupplier(final AssignDeliverySupplierCommand command);

    DeliverySnapshot unassignSupplier(final DeliveryId deliveryId);

    DeliverySnapshot changeRoute(final ChangeDeliveryRouteCommand command);

    DeliverySnapshot changeConditions(final ChangeDeliveryConditionsCommand command);

    DeliverySnapshot registerAttempt(final RegisterDeliveryAttemptCommand command);

    DeliverySnapshot finishDelivery(final DeliveryId deliveryId);

    void registerRecipientSignature(final RegisterRecipientSignatureCommand command);

    void completeHandedOverDelivery(final CompleteHandedOverDeliveryCommand command);

    Optional<Signature> findSignature(final DeliveryId deliveryId);

    void collectShipmentDelivery(final ShipmentId shipmentId, final SupplierId supplierId, final VehicleId vehicleId);

    DeliverySnapshot commentStep(final CommentDeliveryStepCommand command);

    DeliverySnapshot correctStepStatus(final CorrectDeliveryStepStatusCommand command);

    DeliverySnapshot attachStepSignature(final AttachDeliveryStepSignatureCommand command);

    DeliverySnapshot reassignStepCarrier(final ReassignDeliveryStepCarrierCommand command);

    void cancelDelivery(final DeliveryId deliveryId);

    void cancelShipmentDeliveries(final ShipmentId shipmentId);

    List<DeliverySnapshot> findRecentDeliveries(final int offset, final int limit);

    List<DeliverySnapshot> findDeliveriesByDepartment(final DepartmentId departmentId, final int offset, final int limit);

    List<DeliverySnapshot> findDeliveriesBySupplier(final SupplierId supplierId, final int offset, final int limit);

    List<DeliverySnapshot> findDeliveriesCollectedBy(final SupplierId supplierId, final int offset, final int limit);

    DeliverySnapshot findDelivery(final DeliveryId deliveryId);

    DeliverySnapshot findDeliveryByShipmentId(final ShipmentId shipmentId);

    Optional<DeliverySnapshot> findActiveShipmentDelivery(final ShipmentId shipmentId);

    DeliverySnapshot findDeliveryByTrackingNumber(final TrackingNumber trackingNumber);

    DeliverySnapshot findDeliveryByPalletId(final String palletId);

    Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds);
}
