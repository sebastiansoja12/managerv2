package com.warehouse.shipment.infrastructure.adapter.primary;

import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnRequestDetailsDto;
import com.warehouse.commonassets.identificator.TenantId;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.command.ShipmentHandoverCommand;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentApiServiceMapper;
import com.warehouse.shipment.infrastructure.dto.ShipmentBillingPartyDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentHandoverRequestDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPaymentReferenceDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectRequestDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectResponseDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRerouteDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnResponseDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingDto;

public class ShipmentApiServiceAdapter implements ShipmentApiService {

    private final ShipmentPort shipmentPort;
    private final ShipmentApiServiceMapper mapper;
    private final TenantContext tenantContext;

    public ShipmentApiServiceAdapter(final ShipmentPort shipmentPort,
                                     final ShipmentApiServiceMapper mapper,
                                     final TenantContext tenantContext) {
        this.shipmentPort = shipmentPort;
        this.mapper = mapper;
        this.tenantContext = tenantContext;
    }

    @Override
    public ShipmentDetailsDto getShipment(final ShipmentId shipmentId) {
        return mapper.map(shipmentPort.loadShipment(shipmentId));
    }

    @Override
    public Optional<ShipmentDetailsDto> findSourceShipment(final ShipmentId shipmentId) {
        return shipmentPort.findSourceShipment(shipmentId).map(mapper::map);
    }

    @Override
    public Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        return shipmentPort.loadTrackingNumbers(shipmentIds);
    }

    @Override
    public Map<TrackingNumber, ShipmentId> findShipmentIds(final Collection<TrackingNumber> trackingNumbers) {
        return shipmentPort.loadShipmentIds(trackingNumbers);
    }

    @Override
    public ShipmentDetailsDto getShipment(final TrackingNumber trackingNumber) {
        return mapper.map(shipmentPort.loadShipment(trackingNumber));
    }

    @Override
    public ShipmentDocumentDto getShipmentDocument(final ShipmentId shipmentId) {
        return mapper.mapDocument(shipmentPort.loadShipment(shipmentId));
    }

    @Override
    public ShipmentTrackingDto getShipmentTracking(final TrackingNumber trackingNumber) {
        return mapper.mapTracking(shipmentPort.loadShipmentWithRouteLog(trackingNumber));
    }

    @Override
    public ShipmentDetailsDto collectShipment(final TrackingNumber trackingNumber) {
        return mapper.map(shipmentPort.collectShipment(trackingNumber));
    }

    @Override
    public ShipmentDetailsDto handOverShipment(final ShipmentHandoverRequestDto shipmentHandoverRequest) {
        return mapper.map(shipmentPort.handOverShipment(new ShipmentHandoverCommand(
                shipmentHandoverRequest.trackingNumber(), shipmentHandoverRequest.signatureId(),
                new HandoverReceipt(shipmentHandoverRequest.handoverReceipt().handoverPlace(),
                        shipmentHandoverRequest.handoverReceipt().receivedBy(),
                        shipmentHandoverRequest.handoverReceipt().note()))));
    }

    @Override
    public ShipmentDetailsDto loadShipmentOnPallet(final ShipmentId shipmentId) {
        return mapper.map(shipmentPort.loadShipmentOnPallet(shipmentId));
    }

    @Override
    public ShipmentDetailsDto revertShipmentLoadingFromPallet(final ShipmentId shipmentId) {
        return mapper.map(shipmentPort.revertShipmentLoadingFromPallet(shipmentId));
    }

    @Override
    public ShipmentDetailsDto unloadShipmentFromPallet(final ShipmentId shipmentId) {
        return mapper.map(shipmentPort.unloadShipmentFromPallet(shipmentId));
    }

    @Override
    public Optional<ShipmentRerouteDetailsDto> getShipmentForReroute(final TrackingNumber trackingNumber) {
        return shipmentPort.findTenant(trackingNumber)
                .map(tenantId -> tenantContext.runAs(tenantId,
                        () -> mapper.map(shipmentPort.loadShipmentForReroute(trackingNumber))));
    }

    @Override
    public Optional<ShipmentReturnRequestDetailsDto> findShipmentForReturnRequest(final TenantId tenantId,
                                                                                  final TrackingNumber trackingNumber) {
        return tenantContext.runAs(tenantId,
                () -> shipmentPort.findForReturnRequest(trackingNumber).map(mapper::mapReturnRequest));
    }

    @Override
    public Optional<ShipmentPaymentReferenceDto> findPaymentReference(final TrackingNumber trackingNumber) {
        return shipmentPort.findTenant(trackingNumber)
                .map(tenantId -> tenantContext.runAs(tenantId,
                        () -> mapper.mapPaymentReference(tenantId, shipmentPort.loadShipment(trackingNumber))));
    }

    @Override
    public Optional<ShipmentBillingPartyDto> findBillingParty(final PriceQuoteId priceQuoteId) {
        return shipmentPort.findByPriceQuote(priceQuoteId).map(mapper::mapBillingParty);
    }

    @Override
    public ShipmentRejectResponseDto rejectShipment(final ShipmentRejectRequestDto shipmentRejectRequest) {
        return new ShipmentRejectResponseDto(shipmentRejectRequest.shipments().stream()
                .map(item -> {
                    final ShipmentId shipmentId = new ShipmentId(item.shipmentId());
                    try {
                        return mapper.mapRejection(shipmentPort.rejectShipment(shipmentId, item.rejectReason()));
                    } catch (final RuntimeException failure) {
                        return mapper.mapRejectionFailure(shipmentId, failure);
                    }
                })
                .toList());
    }

    @Override
    public void markReturned(final ShipmentId shipmentId) {
        shipmentPort.markReturned(shipmentId);
    }

    @Override
    public void markReturned(final ShipmentId shipmentId, final ShipmentId returnShipmentId) {
        shipmentPort.markReturned(shipmentId, returnShipmentId);
    }

    @Override
    public ShipmentId createReturnShipmentDraft(final ShipmentId shipmentId) {
        return shipmentPort.createReturnShipmentDraft(shipmentId);
    }

    @Override
    public ShipmentReturnResponseDto returnShipment(final ShipmentId shipmentId, final ShipmentId returnShipmentId) {
        return mapper.mapReturn(shipmentPort.returnShipment(shipmentId, returnShipmentId));
    }

    @Override
    public void markReturnShipmentDelivered(final ShipmentId returnShipmentId) {
        shipmentPort.markReturnShipmentDelivered(returnShipmentId);
    }

    @Override
    public void restoreAfterReturnCancellation(final ShipmentId shipmentId) {
        shipmentPort.restoreAfterReturnCancellation(shipmentId);
    }

    @Override
    public void completeReturn(final ShipmentId shipmentId) {
        shipmentPort.notifyShipmentReturnCompleted(shipmentId);
    }

    @Override
    public void notifyDeliveryAttemptFailed(final ShipmentId shipmentId) {
        shipmentPort.reportException(shipmentId, ShipmentExceptionType.DELIVERY_ATTEMPT_FAILED);
    }

    @Override
    public void cancelReturnShipment(final ShipmentId shipmentId) {
        shipmentPort.notifyShipmentReturnCanceled(shipmentId);
    }

    @Override
    public boolean hasAnyShipment() {
        return shipmentPort.hasAnyShipment();
    }
}
