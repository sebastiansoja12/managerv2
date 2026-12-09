package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.domain.vo.ReturnToken;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.terminal.jaxb.DeliveryReturnDetailType;
import com.warehouse.terminal.jaxb.DeliveryReturnResponseDetailType;
import com.warehouse.terminal.jaxb.DeliveryReturnResponseDetailsType;
import com.warehouse.terminal.jaxb.DeliveryStatusEnum;
import com.warehouse.terminal.jaxb.ReturnRequest;
import com.warehouse.terminal.jaxb.ReturnResponse;

public class ReturnMapper {

    public ShipmentReturnCommand map(final TerminalProcessContext context, final ReturnRequest request) {
        final List<ShipmentReturnItem> items = request.getDeliveryReturnDetails() == null
                ? List.of()
                : request.getDeliveryReturnDetails().getDeliveryReturnDetail().stream()
                        .map(this::map)
                        .toList();
        return new ShipmentReturnCommand(context.processId(), context.deviceInformation(), items);
    }

    public ReturnResponse map(final TerminalProcessContext context, final ShipmentReturnResult result) {
        final DeliveryReturnResponseDetailsType details = new DeliveryReturnResponseDetailsType();
        result.details().stream()
                .map(this::map)
                .forEach(details.getDeliveryReturnResponseDetail()::add);

        final ReturnResponse response = new ReturnResponse();
        response.setProcessId(context.processId().value().toString());
        response.setSuccess(result.allSucceeded());
        response.setErrorMessage(result.failureDescription());
        response.setDeliveryReturnResponseDetails(details);
        return response;
    }

    private ShipmentReturnItem map(final DeliveryReturnDetailType detail) {
        return new ShipmentReturnItem(
                detail.getTrackingNumber() == null ? null : new TrackingNumber(detail.getTrackingNumber().trim()),
                new DepartmentCode(detail.getDepartmentCode()),
                new SupplierCode(detail.getSupplierCode()),
                DeliveryStatus.valueOf(detail.getDeliveryStatus().name()),
                detail.getReturnToken() == null ? null : new ReturnToken(detail.getReturnToken()));
    }

    private DeliveryReturnResponseDetailType map(final ShipmentReturnDetail detail) {
        final DeliveryReturnResponseDetailType responseDetail = new DeliveryReturnResponseDetailType();
        responseDetail.setSupplierCode(detail.supplierCode() == null ? null : detail.supplierCode().value());
        responseDetail.setDepartmentCode(detail.departmentCode() == null ? null : detail.departmentCode().value());
        responseDetail.setTrackingNumber(detail.trackingNumber() == null ? null : detail.trackingNumber().value());
        responseDetail.setNewTrackingNumber(
                detail.newTrackingNumber() == null ? null : detail.newTrackingNumber().value());
        responseDetail.setReturnToken(detail.returnToken() == null ? null : detail.returnToken().value());
        responseDetail.setUpdateStatus(detail.updateStatus() == null ? null : detail.updateStatus().name());
        responseDetail.setDeliveryStatus(
                detail.deliveryStatus() == null ? null : DeliveryStatusEnum.valueOf(detail.deliveryStatus().name()));
        responseDetail.setErrorMessage(detail.errorMessage());
        return responseDetail;
    }
}
