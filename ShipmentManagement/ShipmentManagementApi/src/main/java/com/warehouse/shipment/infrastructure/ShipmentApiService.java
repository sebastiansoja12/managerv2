package com.warehouse.shipment.infrastructure;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.infrastructure.dto.ShipmentBillingPartyDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentHandoverRequestDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPaymentReferenceDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectRequestDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectResponseDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRerouteDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnRequestDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnResponseDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingDto;
import com.warehouse.shipment.infrastructure.dto.SourceShipmentDto;

public interface ShipmentApiService {

    ShipmentDetailsDto getShipment(final ShipmentId shipmentId);

    Map<ShipmentId, String> findRecipientPostalCodes(final Collection<ShipmentId> shipmentIds);

    Set<ShipmentId> findCanceledShipmentIds(final Collection<ShipmentId> shipmentIds);

    Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds);

    Map<TrackingNumber, ShipmentId> findShipmentIds(final Collection<TrackingNumber> trackingNumbers);

    ShipmentDetailsDto getShipment(final TrackingNumber trackingNumber);

    ShipmentDocumentDto getShipmentDocument(final ShipmentId shipmentId);

    ShipmentTrackingDto getShipmentTracking(final TrackingNumber trackingNumber);

    ShipmentDetailsDto collectShipment(final TrackingNumber trackingNumber);

    ShipmentDetailsDto acceptShipmentInDepartment(final TrackingNumber trackingNumber);

    ShipmentDetailsDto sendShipmentOutForDelivery(final TrackingNumber trackingNumber);

    ShipmentDetailsDto handOverShipment(final ShipmentHandoverRequestDto shipmentHandoverRequest);

    ShipmentDetailsDto loadShipmentOnPallet(final ShipmentId shipmentId);

    ShipmentDetailsDto revertShipmentLoadingFromPallet(final ShipmentId shipmentId);

    ShipmentDetailsDto unloadShipmentFromPallet(final ShipmentId shipmentId);

    Optional<ShipmentRerouteDetailsDto> getShipmentForReroute(final TrackingNumber trackingNumber);

    Optional<ShipmentReturnRequestDetailsDto> findShipmentForReturnRequest(final OperatorId operatorId,
                                                                           final TrackingNumber trackingNumber);

    Optional<ShipmentPaymentReferenceDto> findPaymentReference(final TrackingNumber trackingNumber);

    Optional<ShipmentBillingPartyDto> findBillingParty(final PriceQuoteId priceQuoteId);

    Optional<SourceShipmentDto> findSourceShipment(final ShipmentId shipmentId);

    ShipmentRejectResponseDto rejectShipment(final ShipmentRejectRequestDto shipmentRejectRequest);

    void markReturned(final ShipmentId shipmentId);

    void markReturned(final ShipmentId shipmentId, final ShipmentId returnShipmentId);

    ShipmentId createReturnShipmentDraft(final ShipmentId shipmentId);

    ShipmentReturnResponseDto returnShipment(final ShipmentId shipmentId, final ShipmentId returnShipmentId);

    void markDelivered(final ShipmentId shipmentId);

    Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId);

    Optional<DepartmentId> resolveDerivedDestinationDepartment(final ShipmentId derivedShipmentId);

    void restoreAfterReturnCancellation(final ShipmentId shipmentId);

    void completeReturn(final ShipmentId shipmentId);

    void cancelReturnShipment(final ShipmentId shipmentId);

    boolean hasAnyShipment();
}
