package com.warehouse.shipment.infrastructure.adapter.primary.mapper;

import com.warehouse.shipment.infrastructure.dto.ShipmentReturnRequestDetailsDto;
import com.warehouse.commonassets.identificator.DepartmentId;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.api.event.snapshot.PaymentStateDto;
import com.warehouse.shipment.application.port.primary.command.ShipmentDeliveryCommand;
import com.warehouse.shipment.application.port.primary.result.ShipmentRejectionResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentRerouteResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentRouteLog;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.vo.Dimensions;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.RouteLogRecord;
import com.warehouse.shipment.domain.vo.RouteLogRecordDetail;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;
import com.warehouse.shipment.domain.vo.Weight;
import com.warehouse.shipment.domain.vo.WeightUnit;
import com.warehouse.shipment.infrastructure.dto.ShipmentBillingPartyDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDimensionsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPartyDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPaymentReferenceDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectRequestItemDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectResponseItemDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRerouteDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnResponseDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingEventDto;
import com.warehouse.shipment.infrastructure.dto.SourceShipmentDto;

@Component
public class ShipmentApiServiceMapper {

    public ShipmentDeliveryCommand mapRejection(final ShipmentRejectRequestItemDto rejection) {
        return new ShipmentDeliveryCommand(new ShipmentId(rejection.shipmentId()), DeliveryMethod.COURIER, null,
                DeliveryStatus.valueOf(rejection.deliveryStatus()));
    }

    public ShipmentRejectResponseItemDto mapRejection(final ShipmentRejectionResult rejection) {
        return new ShipmentRejectResponseItemDto(rejection.shipmentId().getValue(),
                rejection.newShipmentId().getValue(), true, true, null, value(rejection.newTrackingNumber()));
    }

    public ShipmentRejectResponseItemDto mapRejectionFailure(final ShipmentDeliveryCommand rejection,
                                                             final RuntimeException failure) {
        final Long shipmentId = rejection.getShipmentId().getValue();
        return new ShipmentRejectResponseItemDto(shipmentId, shipmentId, false, false, failure.getMessage(), null);
    }

    public ShipmentReturnResponseDto mapReturn(final ShipmentReturnResult shipmentReturn) {
        return new ShipmentReturnResponseDto(shipmentReturn.shipmentId(), shipmentReturn.returnShipmentId(),
                value(shipmentReturn.returnTrackingNumber()));
    }

    public SourceShipmentDto mapSourceShipment(final ShipmentResult sourceShipment) {
        return new SourceShipmentDto(sourceShipment.snapshot().shipmentId(), sourceShipment.snapshot().shipmentStatus());
    }

    private static String value(final TrackingNumber trackingNumber) {
        return trackingNumber == null ? null : trackingNumber.value();
    }

    public ShipmentDetailsDto map(final ShipmentResult shipment) {
        return new ShipmentDetailsDto(
                shipment.snapshot().shipmentId(),
                shipment.snapshot().shipmentStatus(),
                shipment.snapshot().shipmentRelatedId(),
                weightInKilograms(shipment.snapshot().weight()),
                shipment.snapshot().trackingNumber() == null ? null : shipment.snapshot().trackingNumber().value(),
                shipment.snapshot().recipient() == null ? null : shipment.snapshot().recipient().getCity(),
                shipment.snapshot().recipient() == null ? null : shipment.snapshot().recipient().getPostalCode(),
                shipment.snapshot().recipient() == null ? null : shipment.snapshot().recipient().getStreet(),
                shipment.snapshot().recipient() == null || shipment.snapshot().recipient().getCountryCode() == null
                        ? null : shipment.snapshot().recipient().getCountryCode().name(),
                shipment.deliveryDetails() == null ? null : shipment.deliveryDetails().destinationDepartmentId()
        );
    }

    public ShipmentPaymentReferenceDto mapPaymentReference(final OperatorId operatorId, final ShipmentResult shipment) {
        return new ShipmentPaymentReferenceDto(operatorId,
                shipment.snapshot().paymentState() == null
                        ? null : PaymentStateDto.valueOf(shipment.snapshot().paymentState().name()),
                shipment.snapshot().priceQuoteId(),
                shipment.snapshot().billingCustomerId());
    }

    public ShipmentBillingPartyDto mapBillingParty(final ShipmentResult shipment) {
        final ShipmentSnapshot snapshot = shipment.snapshot();
        return new ShipmentBillingPartyDto(snapshot.sender() == null ? null : map(snapshot.sender()),
                snapshot.billingCustomerId());
    }

    public ShipmentDocumentDto mapDocument(final ShipmentResult shipment) {
        final ShipmentSnapshot snapshot = shipment.snapshot();
        return new ShipmentDocumentDto(
                snapshot.shipmentId(),
                snapshot.shipmentRelatedId(),
                snapshot.shipmentStatus(),
                snapshot.trackingNumber() == null ? null : snapshot.trackingNumber().value(),
                weightInKilograms(snapshot.weight()),
                snapshot.sender() == null ? null : map(snapshot.sender()),
                snapshot.recipient() == null ? null : map(snapshot.recipient()),
                snapshot.shipmentPriority(),
                snapshot.serviceLevel() == null ? null : snapshot.serviceLevel().name(),
                snapshot.dimensions() == null ? null : map(snapshot.dimensions())
        );
    }

    public ShipmentTrackingDto mapTracking(final ShipmentRouteLog shipmentRouteLog) {
        final ShipmentSnapshot snapshot = shipmentRouteLog.shipment().snapshot();
        return new ShipmentTrackingDto(
                snapshot.shipmentId(),
                snapshot.trackingNumber() == null ? null : snapshot.trackingNumber().value(),
                snapshot.shipmentStatus(),
                snapshot.createdAt(),
                snapshot.updatedAt(),
                snapshot.sender() == null ? null : map(snapshot.sender()),
                snapshot.recipient() == null ? null : map(snapshot.recipient()),
                mapEvents(shipmentRouteLog.routeLog())
        );
    }

    private List<ShipmentTrackingEventDto> mapEvents(final RouteLogRecord routeLog) {
        if (routeLog == null || routeLog.routeLogRecordDetails() == null
                || routeLog.routeLogRecordDetails().routeLogRecordDetailSet() == null) {
            return List.of();
        }
        return routeLog.routeLogRecordDetails().routeLogRecordDetailSet().stream()
                .sorted(Comparator.comparing(RouteLogRecordDetail::timestamp,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(detail -> new ShipmentTrackingEventDto(
                        detail.timestamp(),
                        detail.shipmentStatus(),
                        detail.processType(),
                        routeLog.processId(),
                        detail.departmentCode(),
                        detail.username(),
                        detail.description()))
                .toList();
    }

    private BigDecimal weightInKilograms(final Weight weight) {
        if (weight == null) {
            return null;
        }
        return WeightUnit.G.equals(weight.unit()) ? weight.value().movePointLeft(3) : weight.value();
    }

    public ShipmentRerouteDetailsDto map(final ShipmentRerouteResult shipmentRerouteResult) {
        final ShipmentSnapshot snapshot = shipmentRerouteResult.snapshot();
        return new ShipmentRerouteDetailsDto(
                snapshot.shipmentId(),
                snapshot.trackingNumber(),
                snapshot.shipmentStatus(),
                shipmentRerouteResult.reroutable(),
                map(snapshot.sender()),
                map(snapshot.recipient())
        );
    }

    public ShipmentReturnRequestDetailsDto mapReturnRequest(final ShipmentRerouteResult shipmentRerouteResult,
                                                            final DepartmentId destinationDepartmentId) {
        final ShipmentSnapshot snapshot = shipmentRerouteResult.snapshot();
        return new ShipmentReturnRequestDetailsDto(
                snapshot.shipmentId(),
                snapshot.trackingNumber(),
                snapshot.shipmentStatus(),
                map(snapshot.recipient()),
                destinationDepartmentId
        );
    }

    private ShipmentDimensionsDto map(final Dimensions dimensions) {
        return new ShipmentDimensionsDto(
                dimensions.length(),
                dimensions.width(),
                dimensions.height(),
                dimensions.unit().name()
        );
    }

    private ShipmentPartyDto map(final Party party) {
        return new ShipmentPartyDto(
                party.getFirstName(),
                party.getLastName(),
                party.getEmail(),
                party.getTelephoneNumber(),
                party.getCity(),
                party.getPostalCode(),
                party.getStreet(),
                party.getCountryCode() != null ? party.getCountryCode().name() : null
        );
    }
}
