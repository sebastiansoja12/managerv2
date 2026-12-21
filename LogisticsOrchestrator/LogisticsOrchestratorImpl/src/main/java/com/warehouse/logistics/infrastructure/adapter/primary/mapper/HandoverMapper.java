package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.domain.enumeration.HandoverType;
import com.warehouse.logistics.domain.vo.HandoverCode;
import com.warehouse.logistics.domain.vo.HandoverShipment;
import com.warehouse.terminal.jaxb.HandoverDetailType;
import com.warehouse.terminal.jaxb.HandoverDetailsType;
import com.warehouse.terminal.jaxb.HandoverPlaceType;
import com.warehouse.terminal.jaxb.HandoverRequest;
import com.warehouse.terminal.jaxb.HandoverResponse;
import com.warehouse.terminal.jaxb.HandoverResponseDetailType;
import com.warehouse.terminal.jaxb.HandoverResponseDetailsType;
import com.warehouse.terminal.jaxb.IdentificationMethodType;

public class HandoverMapper {

    public ShipmentHandoverRequest map(final ProcessId processId, final HandoverRequest handoverRequest) {
        final HandoverDetailsType handoverDetails = handoverRequest.getHandoverDetails();
        if (handoverDetails == null) {
            return new ShipmentHandoverRequest(processId, List.of(), null, null, false, HandoverPlace.RECIPIENT, null);
        }
        final List<HandoverShipment> shipments = handoverDetails.getHandoverDetail()
                .stream()
                .map(this::map)
                .toList();
        return new ShipmentHandoverRequest(processId, shipments, trim(handoverDetails.getRecipientName()),
                handoverDetails.getSignature(), Boolean.TRUE.equals(handoverDetails.isRegisteredOffline()),
                map(handoverDetails.getHandoverPlace()),
                handoverDetails.getHandoverNote());
    }

    public HandoverResponse map(final ProcessId processId, final ShipmentHandoverResponse response) {
        final HandoverResponseDetailsType details = new HandoverResponseDetailsType();
        response.details()
                .stream()
                .map(this::map)
                .forEach(details.getHandoverResponseDetail()::add);

        final HandoverResponse handoverResponse = new HandoverResponse();
        handoverResponse.setProcessId(processId.value().toString());
        handoverResponse.setSuccess(response.allHandedOver());
        handoverResponse.setErrorMessage(response.failureDescription());
        handoverResponse.setHandoverResponseDetails(details);
        return handoverResponse;
    }

    private HandoverShipment map(final HandoverDetailType handoverDetail) {
        final String code = trim(handoverDetail.getHandoverCode());
        return new HandoverShipment(new TrackingNumber(trim(handoverDetail.getTrackingNumber())),
                code == null || code.isEmpty() ? null : new HandoverCode(code),
                map(handoverDetail.getIdentificationMethod()));
    }

    private HandoverType map(final IdentificationMethodType type) {
        return switch (type) {
            case SCANNED -> HandoverType.SCANNED;
            case MANUAL -> HandoverType.MANUAL;
            case null -> HandoverType.UNKNOWN;
        };
    }

    private HandoverPlace map(final HandoverPlaceType handoverPlace) {
        return switch (handoverPlace) {
            case null -> HandoverPlace.RECIPIENT;
            case RECIPIENT -> HandoverPlace.RECIPIENT;
            case NEIGHBOUR -> HandoverPlace.NEIGHBOUR;
            case SAFE_PLACE -> HandoverPlace.SAFE_PLACE;
        };
    }

    private HandoverResponseDetailType map(final ShipmentHandoverDetail detail) {
        final HandoverResponseDetailType responseDetail = new HandoverResponseDetailType();
        responseDetail.setTrackingNumber(detail.trackingNumber().value());
        responseDetail.setSuccess(detail.handedOver());
        responseDetail.setErrorCode(detail.errorCode());
        responseDetail.setErrorMessage(detail.errorMessage());
        return responseDetail;
    }

    private String trim(final String value) {
        return value == null ? null : value.trim();
    }
}
