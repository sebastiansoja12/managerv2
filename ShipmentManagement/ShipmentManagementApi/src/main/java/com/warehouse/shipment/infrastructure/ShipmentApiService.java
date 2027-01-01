package com.warehouse.shipment.infrastructure;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

import com.warehouse.commonassets.identificator.TenantId;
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

public interface ShipmentApiService {

    ShipmentDetailsDto getShipment(final ShipmentId shipmentId);

    Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds);

    Map<TrackingNumber, ShipmentId> findShipmentIds(final Collection<TrackingNumber> trackingNumbers);

    ShipmentDetailsDto getShipment(final TrackingNumber trackingNumber);

    Optional<ShipmentDetailsDto> findSourceShipment(final ShipmentId shipmentId);

    ShipmentDocumentDto getShipmentDocument(final ShipmentId shipmentId);

    ShipmentTrackingDto getShipmentTracking(final TrackingNumber trackingNumber);

    ShipmentDetailsDto collectShipment(final TrackingNumber trackingNumber);

    ShipmentDetailsDto handOverShipment(final ShipmentHandoverRequestDto shipmentHandoverRequest);

    ShipmentDetailsDto loadShipmentOnPallet(final ShipmentId shipmentId);

    ShipmentDetailsDto revertShipmentLoadingFromPallet(final ShipmentId shipmentId);

    ShipmentDetailsDto unloadShipmentFromPallet(final ShipmentId shipmentId);

    Optional<ShipmentRerouteDetailsDto> getShipmentForReroute(final TrackingNumber trackingNumber);

    Optional<ShipmentReturnRequestDetailsDto> findShipmentForReturnRequest(final TenantId tenantId,
                                                                           final TrackingNumber trackingNumber);

    Optional<ShipmentPaymentReferenceDto> findPaymentReference(final TrackingNumber trackingNumber);

    Optional<ShipmentBillingPartyDto> findBillingParty(final PriceQuoteId priceQuoteId);

    ShipmentRejectResponseDto rejectShipment(final ShipmentRejectRequestDto shipmentRejectRequest);

    void markReturned(final ShipmentId shipmentId);

    void markReturned(final ShipmentId shipmentId, final ShipmentId returnShipmentId);

    ShipmentId createReturnShipmentDraft(final ShipmentId shipmentId);

    ShipmentReturnResponseDto returnShipment(final ShipmentId shipmentId, final ShipmentId returnShipmentId);

    void markReturnShipmentDelivered(final ShipmentId returnShipmentId);

    void restoreAfterReturnCancellation(final ShipmentId shipmentId);

    void completeReturn(final ShipmentId shipmentId);

    void notifyDeliveryAttemptFailed(final ShipmentId shipmentId);

    void cancelReturnShipment(final ShipmentId shipmentId);

    boolean hasAnyShipment();
}
