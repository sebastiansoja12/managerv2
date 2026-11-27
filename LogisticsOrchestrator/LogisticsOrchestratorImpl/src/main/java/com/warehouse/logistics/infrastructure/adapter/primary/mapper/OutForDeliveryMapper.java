package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentOutForDeliveryCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryResult;
import com.warehouse.terminal.jaxb.OutForDeliveryDetailType;
import com.warehouse.terminal.jaxb.OutForDeliveryRequest;
import com.warehouse.terminal.jaxb.OutForDeliveryResponse;
import com.warehouse.terminal.jaxb.OutForDeliveryResponseDetailType;
import com.warehouse.terminal.jaxb.OutForDeliveryResponseDetailsType;

public class OutForDeliveryMapper {

    public ShipmentOutForDeliveryCommand map(final ProcessId processId,
                                             final OutForDeliveryRequest outForDeliveryRequest) {
        final List<TrackingNumber> trackingNumbers = outForDeliveryRequest.getOutForDeliveryDetails() == null
                ? List.of()
                : outForDeliveryRequest.getOutForDeliveryDetails().getOutForDeliveryDetail()
                        .stream()
                        .map(this::map)
                        .toList();
        return new ShipmentOutForDeliveryCommand(processId, trackingNumbers);
    }

    public OutForDeliveryResponse map(final ProcessId processId, final ShipmentOutForDeliveryResult result) {
        final OutForDeliveryResponseDetailsType details = new OutForDeliveryResponseDetailsType();
        result.details()
                .stream()
                .map(this::map)
                .forEach(details.getOutForDeliveryResponseDetail()::add);

        final OutForDeliveryResponse outForDeliveryResponse = new OutForDeliveryResponse();
        outForDeliveryResponse.setProcessId(processId.value().toString());
        outForDeliveryResponse.setSuccess(result.allSentOut());
        outForDeliveryResponse.setErrorMessage(result.failureDescription());
        outForDeliveryResponse.setOutForDeliveryResponseDetails(details);
        return outForDeliveryResponse;
    }

    private TrackingNumber map(final OutForDeliveryDetailType outForDeliveryDetail) {
        final String trackingNumber = outForDeliveryDetail.getTrackingNumber();
        return new TrackingNumber(trackingNumber == null ? null : trackingNumber.trim());
    }

    private OutForDeliveryResponseDetailType map(final ShipmentOutForDeliveryDetail detail) {
        final OutForDeliveryResponseDetailType responseDetail = new OutForDeliveryResponseDetailType();
        responseDetail.setTrackingNumber(detail.trackingNumber().value());
        responseDetail.setSuccess(detail.sentOut());
        responseDetail.setErrorMessage(detail.errorMessage());
        return responseDetail;
    }
}
