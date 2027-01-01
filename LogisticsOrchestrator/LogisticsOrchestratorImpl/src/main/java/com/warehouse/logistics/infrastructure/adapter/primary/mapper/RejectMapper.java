package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectDetail;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.logistics.domain.vo.RejectReason;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.terminal.jaxb.DeliveryRejectDetailType;
import com.warehouse.terminal.jaxb.DeliveryRejectResponseDetailType;
import com.warehouse.terminal.jaxb.DeliveryRejectResponseDetailsType;
import com.warehouse.terminal.jaxb.DeliveryStatusEnum;
import com.warehouse.terminal.jaxb.RejectRequest;
import com.warehouse.terminal.jaxb.RejectResponse;

public class RejectMapper {

    public DeliveryRejectRequest map(final TerminalProcessContext context, final RejectRequest request) {
        final List<ShipmentRejectItem> items = request.getDeliveryRejectDetails() == null
                ? List.of()
                : request.getDeliveryRejectDetails().getDeliveryRejectDetail().stream()
                        .map(this::map)
                        .toList();
        return new DeliveryRejectRequest(context.processId(), context.deviceInformation(), items);
    }

    public RejectResponse map(final TerminalProcessContext context, final DeliveryRejectResponse result) {
        final DeliveryRejectResponseDetailsType details = new DeliveryRejectResponseDetailsType();
        result.details().stream()
                .map(this::map)
                .forEach(details.getDeliveryRejectResponseDetail()::add);

        final RejectResponse response = new RejectResponse();
        response.setProcessId(context.processId().value().toString());
        response.setSuccess(result.allSucceeded());
        response.setErrorMessage(result.failureDescription());
        response.setDeliveryRejectResponseDetails(details);
        return response;
    }

    private ShipmentRejectItem map(final DeliveryRejectDetailType detail) {
        return new ShipmentRejectItem(
                detail.getTrackingNumber() == null ? null : new TrackingNumber(detail.getTrackingNumber().trim()),
                new DepartmentCode(detail.getDepartmentCode()),
                new SupplierCode(detail.getSupplierCode()),
                DeliveryStatus.valueOf(detail.getDeliveryStatus().name()),
                new RejectReason(detail.getRejectReason()));
    }

    private DeliveryRejectResponseDetailType map(final ShipmentRejectDetail detail) {
        final DeliveryRejectResponseDetailType responseDetail = new DeliveryRejectResponseDetailType();
        responseDetail.setSupplierCode(detail.supplierCode() == null ? null : detail.supplierCode().value());
        responseDetail.setDepartmentCode(detail.departmentCode() == null ? null : detail.departmentCode().value());
        responseDetail.setTrackingNumber(detail.trackingNumber() == null ? null : detail.trackingNumber().value());
        responseDetail.setNewTrackingNumber(
                detail.newTrackingNumber() == null ? null : detail.newTrackingNumber().value());
        responseDetail.setDeliveryStatus(
                detail.deliveryStatus() == null ? null : DeliveryStatusEnum.valueOf(detail.deliveryStatus().name()));
        responseDetail.setRejectReason(detail.rejectReason() == null ? null : detail.rejectReason().value());
        responseDetail.setSuccess(detail.success());
        responseDetail.setErrorMessage(detail.errorMessage());
        return responseDetail;
    }
}
