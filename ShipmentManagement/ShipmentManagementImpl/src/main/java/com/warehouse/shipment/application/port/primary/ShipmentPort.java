package com.warehouse.shipment.application.port.primary;

import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.shipment.application.port.primary.command.*;
import com.warehouse.shipment.application.port.primary.result.*;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PersonType;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.*;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;


public interface ShipmentPort {

    Result<ShipmentCreateResponse, ErrorCode> ship(final ShipmentCreateCommand request);

    void changePersonTo(final Party party, final PersonType personType, final ShipmentId shipmentId);

    void changeShipmentTypeTo(final ChangeShipmentTypeRequest request);

    void markDelivered(final ShipmentId shipmentId);

    void markReturnShipmentDelivered(final ShipmentId returnShipmentId);

    void markDelivered(final ShipmentId shipmentId, final HandoverReceipt handoverReceipt);

    Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId);

    Optional<DepartmentId> resolveDerivedDestinationDepartment(final ShipmentId derivedShipmentId);

    ShipmentResult loadShipment(final ShipmentId shipmentId);

    Map<ShipmentId, String> loadRecipientPostalCodes(final Collection<ShipmentId> shipmentIds);

    Set<ShipmentId> loadCanceledShipmentIds(final Collection<ShipmentId> shipmentIds);

    Map<ShipmentId, TrackingNumber> loadTrackingNumbers(final Collection<ShipmentId> shipmentIds);

    Map<TrackingNumber, ShipmentId> loadShipmentIds(final Collection<TrackingNumber> trackingNumbers);

    ShipmentResult loadShipment(final TrackingNumber trackingNumber);

    ShipmentId findShipmentId(final TrackingNumber trackingNumber);

    ShipmentRouteLog loadShipmentWithRouteLog(final ShipmentId shipmentId);

    ShipmentRouteLog loadShipmentWithRouteLog(final TrackingNumber trackingNumber);

    ShipmentResult collectShipment(final TrackingNumber trackingNumber);

    ShipmentResult acceptShipmentInDepartment(final TrackingNumber trackingNumber);

    ShipmentResult sendShipmentOutForDelivery(final TrackingNumber trackingNumber);

    ShipmentResult handOverShipment(final ShipmentHandoverCommand command);

    ShipmentResult loadShipmentOnPallet(final ShipmentId shipmentId);

    ShipmentResult revertShipmentLoadingFromPallet(final ShipmentId shipmentId);

    ShipmentResult unloadShipmentFromPallet(final ShipmentId shipmentId);

    Optional<TenantId> findTenant(final TrackingNumber trackingNumber);

    Optional<ShipmentResult> findSourceShipment(final ShipmentId shipmentId);

    Optional<ShipmentResult> findByPriceQuote(final PriceQuoteId priceQuoteId);

    ShipmentRerouteResult loadShipmentForReroute(final TrackingNumber trackingNumber);

    Optional<ShipmentReturnRequestResult> findForReturnRequest(final TrackingNumber trackingNumber);

    ShipmentRerouteResult reroute(final ShipmentRerouteCommand command);

    boolean existsShipment(final ShipmentId shipmentId);

    void processShipmentDelivery(final ShipmentDeliveryCommand command);

    ShipmentRejectionResult rejectShipment(final ShipmentDeliveryCommand command);

    void cancel(final ShipmentId shipmentId);

    void markLost(final ShipmentId shipmentId);

    void reportException(final ShipmentId shipmentId, final ShipmentExceptionType exceptionType);

    void markAsPaid(final PriceQuoteId priceQuoteId);

    void cancelForExpiredPayment(final PriceQuoteId priceQuoteId);

    void returnAfterIncident(final ShipmentId shipmentId);

    void cancelAfterIncident(final ShipmentId shipmentId);

    void repackAfterIncident(final ShipmentId shipmentId, final PackagingType packagingType, final Weight weight,
                             final Dimensions dimensions);

    void changeShipmentTypeTo(final ShipmentId shipmentId,
                              final ShipmentType shipmentType,
                              final ShipmentId relatedShipmentId);

    void lockShipment(final ShipmentId shipmentId);

    void redirectShipmentToSender(final ShipmentId shipmentId);

    void markReturned(final ShipmentId shipmentId);

    ShipmentReturnResult returnShipment(final ShipmentId shipmentId, final ShipmentId returnShipmentId);

    void markReturned(final ShipmentId shipmentId, final ShipmentId returnShipmentId);

    ShipmentId createReturnShipmentDraft(final ShipmentId shipmentId);

    void restoreAfterReturnCancellation(final ShipmentId shipmentId);

    void notifyShipmentReturnCompleted(final ShipmentId shipmentId);

    void notifyShipmentReturnCanceled(final ShipmentId shipmentId);

    void returnToSender(final ShipmentId shipmentId);

    boolean hasAnyShipment();

    boolean isTenantActive(final TenantId tenantId);

    ShipmentOwnerContext findContext(final TrackingNumber trackingNumber);

    void notifyAcceptedAfterFound(final ShipmentId shipmentId);

    void notifyIncidentOpened(final ShipmentId shipmentId);

    void notifyIncidentClosed(final ShipmentId shipmentId);
}
