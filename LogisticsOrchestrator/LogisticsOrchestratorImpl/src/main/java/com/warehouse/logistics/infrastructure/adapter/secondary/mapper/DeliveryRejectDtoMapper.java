package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.ProcessTypeDto;
import com.warehouse.delivery.dto.ShipmentIdDto;
import com.warehouse.deliveryreject.dto.DeliveryRejectDetailsDto;
import com.warehouse.deliveryreject.dto.DeliveryRejectResponseDetailsDto;
import com.warehouse.deliveryreject.dto.RejectReasonDto;
import com.warehouse.deliveryreject.dto.SupplierCodeDto;
import com.warehouse.deliveryreject.dto.request.DeliveryRejectRequestDto;
import com.warehouse.deliveryreject.dto.response.DeliveryRejectResponseDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectResult;
import com.warehouse.logistics.domain.vo.RejectReason;

public class DeliveryRejectDtoMapper {

    private final DeviceInformationDtoMapper deviceInformationDtoMapper;

    public DeliveryRejectDtoMapper(final DeviceInformationDtoMapper deviceInformationDtoMapper) {
        this.deviceInformationDtoMapper = deviceInformationDtoMapper;
    }

    public DeliveryRejectRequestDto map(final ShipmentRejectCommand command) {
        final List<DeliveryRejectDetailsDto> details = command.items().stream()
                .map(this::map)
                .toList();
        return new DeliveryRejectRequestDto(details, deviceInformationDtoMapper.map(command.deviceInformation()),
                ProcessTypeDto.REJECT, command.processId().value());
    }

    public ShipmentRejectResult map(final DeliveryRejectResponseDto response) {
        final List<DeliveryRejectResponseDetailsDto> details = response.deliveryRejectResponseDetails() == null
                ? List.of()
                : response.deliveryRejectResponseDetails();
        return new ShipmentRejectResult(details.stream().map(this::map).toList());
    }

    private DeliveryRejectDetailsDto map(final ShipmentRejectItem item) {
        return new DeliveryRejectDetailsDto(
                item.trackingNumber(),
                new DepartmentCodeDto(item.departmentCode().value()),
                new SupplierCodeDto(item.supplierCode().value()),
                DeliveryStatusDto.valueOf(item.deliveryStatus().name()),
                new RejectReasonDto(item.rejectReason().value()));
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
