package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.domain.enumeration.CollectType;
import com.warehouse.logistics.domain.vo.CollectDetail;
import com.warehouse.terminal.jaxb.*;

import java.util.List;

public class CollectMapper {

    public DeliveryCollectRequest map(final ProcessId processId, final CollectRequest collectRequest) {
        final List<CollectDetail> collectDetails = collectRequest.getCollectDetails() == null
                ? List.of()
                : collectRequest.getCollectDetails().getCollectDetail()
                        .stream()
                        .map(this::map)
                        .toList();
        return new DeliveryCollectRequest(processId, collectDetails);
    }

    public CollectResponse map(final ProcessId processId, final DeliveryCollectResponse result) {
        final CollectResponseDetailsType details = new CollectResponseDetailsType();
        result.details()
                .stream()
                .map(this::map)
                .forEach(details.getCollectResponseDetail()::add);

        final CollectResponse collectResponse = new CollectResponse();
        collectResponse.setProcessId(processId.value().toString());
        collectResponse.setSuccess(result.allCollected());
        collectResponse.setErrorMessage(result.failureDescription());
        collectResponse.setCollectResponseDetails(details);
        return collectResponse;
    }

    private CollectDetail map(final CollectDetailType collectDetail) {
        final String trackingNumber = collectDetail.getTrackingNumber();
        return new CollectDetail(new TrackingNumber(trackingNumber == null ? null : trackingNumber.trim()),
                map(collectDetail.getIdentificationMethod()));
    }

    private CollectResponseDetailType map(final ShipmentCollectDetail detail) {
        final CollectResponseDetailType responseDetail = new CollectResponseDetailType();
        responseDetail.setTrackingNumber(detail.trackingNumber().value());
        responseDetail.setSuccess(detail.collected());
        responseDetail.setErrorCode(detail.errorCode());
        responseDetail.setErrorMessage(detail.errorMessage());
        return responseDetail;
    }

    private CollectType map(final IdentificationMethodType type) {
        return switch (type) {
            case SCANNED -> CollectType.SCANNED;
            case MANUAL -> CollectType.MANUAL;
            case null -> CollectType.UNKNOWN;
        };
    }
}
