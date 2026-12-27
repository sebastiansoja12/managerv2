package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResponse;
import com.warehouse.terminal.jaxb.*;

import java.util.List;

public class AcceptMapper {

    public ShipmentAcceptRequest map(final ProcessId processId, final AcceptRequest acceptRequest) {
        final List<TrackingNumber> trackingNumbers = acceptRequest.getAcceptDetails() == null
                ? List.of()
                : acceptRequest.getAcceptDetails().getAcceptDetail()
                        .stream()
                        .map(this::map)
                        .toList();
		final String supplierCodeFromAcceptRequest = acceptRequest.getAcceptDetails() != null
				? acceptRequest.getAcceptDetails().getSupplierCode()
				: null;
        final SupplierCode deliveringSupplierCode = new SupplierCode(supplierCodeFromAcceptRequest);
        return new ShipmentAcceptRequest(processId, deliveringSupplierCode, trackingNumbers);
    }

    public AcceptResponse map(final ProcessId processId, final ShipmentAcceptResponse result) {
        final AcceptResponseDetailsType details = new AcceptResponseDetailsType();
        result.details()
                .stream()
                .map(this::map)
                .forEach(details.getAcceptResponseDetail()::add);

        final AcceptResponse acceptResponse = new AcceptResponse();
        acceptResponse.setProcessId(processId.value().toString());
        acceptResponse.setSuccess(result.allAccepted());
        acceptResponse.setErrorMessage(result.failureDescription());
        acceptResponse.setAcceptResponseDetails(details);
        return acceptResponse;
    }

    private TrackingNumber map(final AcceptDetailType acceptDetail) {
        final String trackingNumber = acceptDetail.getTrackingNumber();
        return new TrackingNumber(trackingNumber == null ? null : trackingNumber.trim());
    }

    private AcceptResponseDetailType map(final ShipmentAcceptDetail detail) {
        final AcceptResponseDetailType responseDetail = new AcceptResponseDetailType();
        responseDetail.setTrackingNumber(detail.trackingNumber().value());
        responseDetail.setSuccess(detail.accepted());
        responseDetail.setErrorMessage(detail.errorMessage());
        return responseDetail;
    }
}
