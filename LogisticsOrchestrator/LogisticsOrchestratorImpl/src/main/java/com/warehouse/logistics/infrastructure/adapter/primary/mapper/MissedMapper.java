package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.terminal.jaxb.DeliveryMissedDetailType;
import com.warehouse.terminal.jaxb.DeliveryMissedResponseDetailType;
import com.warehouse.terminal.jaxb.DeliveryMissedResponseDetailsType;
import com.warehouse.terminal.jaxb.MissedRequest;
import com.warehouse.terminal.jaxb.MissedResponse;

public class MissedMapper {

    public ShipmentMissedCommand map(final TerminalProcessContext context, final MissedRequest request) {
        final List<ShipmentMissedItem> items = request.getDeliveryMissedDetails() == null
                ? List.of()
                : request.getDeliveryMissedDetails().getDeliveryMissedDetail().stream()
                        .map(this::map)
                        .toList();
        return new ShipmentMissedCommand(context.processId(), context.deviceInformation(), items);
    }

    public MissedResponse map(final TerminalProcessContext context, final ShipmentMissedResult result) {
        final DeliveryMissedResponseDetailsType details = new DeliveryMissedResponseDetailsType();
        result.details()
                .stream()
                .map(this::map)
                .forEach(details.getDeliveryMissedResponseDetail()::add);

        final MissedResponse response = new MissedResponse();
        response.setProcessId(context.processId().value().toString());
        response.setSuccess(true);
        response.setDeliveryMissedResponseDetails(details);
        return response;
    }

    private DeliveryMissedResponseDetailType map(final ShipmentMissedDetail detail) {
        final DeliveryMissedResponseDetailType responseDetail = new DeliveryMissedResponseDetailType();
        responseDetail.setTrackingNumber(detail.trackingNumber().value());
        responseDetail.setDeliveryAttemptNumber(detail.deliveryAttemptNumber());
        responseDetail.setMaxDeliveryAttempts(detail.maxDeliveryAttempts());
        return responseDetail;
    }

    private ShipmentMissedItem map(final DeliveryMissedDetailType detail) {
        return new ShipmentMissedItem(
                detail.getTrackingNumber() == null ? null : new TrackingNumber(detail.getTrackingNumber().trim()),
                new DepartmentCode(detail.getDepartmentCode()),
                new SupplierCode(detail.getSupplierCode()),
                DeliveryStatus.valueOf(detail.getDeliveryStatus().name()));
    }
}
