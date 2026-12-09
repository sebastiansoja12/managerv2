package com.warehouse.shipment.infrastructure.adapter.primary;

import com.warehouse.shipment.application.port.primary.result.ShipmentRerouteResult;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnRequestDetailsDto;
import com.warehouse.commonassets.identificator.OperatorId;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.DepartmentId;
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
import com.warehouse.shipment.infrastructure.dto.SourceShipmentDto;

public class ShipmentApiServiceAdapter implements ShipmentApiService {

    private final ShipmentPort shipmentPort;
    private final ShipmentApiServiceMapper mapper;
    private final OperatorContext operatorContext;

    public ShipmentApiServiceAdapter(final ShipmentPort shipmentPort,
                                     final ShipmentApiServiceMapper mapper,
                                     final OperatorContext operatorContext) {
        this.shipmentPort = shipmentPort;
        this.mapper = mapper;
        this.operatorContext = operatorContext;
    }

    @Override
    public ShipmentDetailsDto getShipment(final ShipmentId shipmentId) {
        return mapper.map(shipmentPort.loadShipment(shipmentId));
    }

    @Override
    public Map<ShipmentId, String> findRecipientPostalCodes(final Collection<ShipmentId> shipmentIds) {
        return shipmentPort.loadRecipientPostalCodes(shipmentIds);
    }

    @Override
    public Set<ShipmentId> findCanceledShipmentIds(final Collection<ShipmentId> shipmentIds) {
        return shipmentPort.loadCanceledShipmentIds(shipmentIds);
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
    public ShipmentDetailsDto acceptShipmentInDepartment(final TrackingNumber trackingNumber) {
        return mapper.map(shipmentPort.acceptShipmentInDepartment(trackingNumber));
    }

    @Override
    public ShipmentDetailsDto sendShipmentOutForDelivery(final TrackingNumber trackingNumber) {
        return mapper.map(shipmentPort.sendShipmentOutForDelivery(trackingNumber));
    }

    @Override
    public ShipmentDetailsDto handOverShipment(final ShipmentHandoverRequestDto shipmentHandoverRequest) {
        return mapper.map(shipmentPort.handOverShipment(new ShipmentHandoverCommand(
                shipmentHandoverRequest.trackingNumber())));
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
        return shipmentPort.findOperator(trackingNumber)
                .map(operatorId -> operatorContext.runAs(operatorId,
                        () -> mapper.map(shipmentPort.loadShipmentForReroute(trackingNumber))));
    }

    @Override
    public Optional<ShipmentReturnRequestDetailsDto> findShipmentForReturnRequest(final OperatorId operatorId,
                                                                                  final TrackingNumber trackingNumber) {
        return shipmentPort.findOperator(trackingNumber)
                .filter(operatorId::equals)
                .flatMap(shipmentOperatorId -> operatorContext.runAs(shipmentOperatorId, () -> {
                    final ShipmentRerouteResult shipment = shipmentPort.loadShipmentForReroute(trackingNumber);
                    return shipmentPort.resolveDestinationDepartment(shipment.snapshot().shipmentId())
                            .map(departmentId -> mapper.mapReturnRequest(shipment, departmentId));
                }));
    }

    @Override
    public Optional<ShipmentPaymentReferenceDto> findPaymentReference(final TrackingNumber trackingNumber) {
        return shipmentPort.findOperator(trackingNumber)
                .map(operatorId -> operatorContext.runAs(operatorId,
                        () -> mapper.mapPaymentReference(operatorId, shipmentPort.loadShipment(trackingNumber))));
    }

    @Override
    public Optional<ShipmentBillingPartyDto> findBillingParty(final PriceQuoteId priceQuoteId) {
        return shipmentPort.findByPriceQuote(priceQuoteId).map(mapper::mapBillingParty);
    }

    @Override
    public Optional<SourceShipmentDto> findSourceShipment(final ShipmentId shipmentId) {
        return shipmentPort.findSourceShipment(shipmentId).map(mapper::mapSourceShipment);
    }

    @Override
    public ShipmentRejectResponseDto rejectShipment(final ShipmentRejectRequestDto shipmentRejectRequest) {
        return new ShipmentRejectResponseDto(shipmentRejectRequest.shipments().stream()
                .map(mapper::mapRejection)
                .map(command -> {
                    try {
                        return mapper.mapRejection(shipmentPort.rejectShipment(command));
                    } catch (final RuntimeException failure) {
                        return mapper.mapRejectionFailure(command, failure);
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
    public void markDelivered(final ShipmentId shipmentId) {
        shipmentPort.markDelivered(shipmentId);
    }

    @Override
    public Optional<DepartmentId> resolveDestinationDepartment(final ShipmentId shipmentId) {
        return shipmentPort.resolveDestinationDepartment(shipmentId);
    }

    @Override
    public Optional<DepartmentId> resolveDerivedDestinationDepartment(final ShipmentId derivedShipmentId) {
        return shipmentPort.resolveDerivedDestinationDepartment(derivedShipmentId);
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
    public void cancelReturnShipment(final ShipmentId shipmentId) {
        shipmentPort.notifyShipmentReturnCanceled(shipmentId);
    }

    @Override
    public boolean hasAnyShipment() {
        return shipmentPort.hasAnyShipment();
    }
}
