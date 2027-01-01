package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.delivery.dto.ShipmentIdDto;
import com.warehouse.deliveryreject.dto.DeliveryRejectResponseDetailsDto;
import com.warehouse.deliveryreject.dto.response.DeliveryRejectResponseDto;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectDetail;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.logistics.domain.vo.RejectReason;

public class DeliveryRejectResponseMapper {

    public DeliveryRejectResponse map(final DeliveryRejectResponseDto response) {
        final List<DeliveryRejectResponseDetailsDto> details = response.deliveryRejectResponseDetails() == null
                ? List.of()
                : response.deliveryRejectResponseDetails();
        return new DeliveryRejectResponse(details.stream().map(this::map).toList());
    }

    private ShipmentRejectDetail map(final DeliveryRejectResponseDetailsDto dto) {
        return new ShipmentRejectDetail(
                dto.getTrackingNumber(),
                dto.getNewTrackingNumber(),
                map(dto.getShipmentId()),
                map(dto.getNewShipmentId()),
                dto.getSupplierCode() == null ? null : new SupplierCode(dto.getSupplierCode().value()),
                dto.getDepartmentCode() == null ? null : new DepartmentCode(dto.getDepartmentCode().value()),
                dto.getDeliveryStatus() == null ? null : DeliveryStatus.valueOf(dto.getDeliveryStatus().name()),
                dto.getRejectReason() == null ? null : new RejectReason(dto.getRejectReason().value()),
                !Boolean.FALSE.equals(dto.getSuccess()),
                dto.getErrorMessage());
    }

    private ShipmentId map(final ShipmentIdDto shipmentId) {
        return shipmentId == null ? null : new ShipmentId(shipmentId.value());
    }
}
