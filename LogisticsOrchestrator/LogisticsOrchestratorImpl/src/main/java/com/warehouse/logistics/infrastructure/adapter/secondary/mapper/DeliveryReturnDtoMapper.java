package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.ProcessTypeDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ShipmentIdDto;
import com.warehouse.delivery.dto.SupplierCodeDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnDetailsDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnRequestDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnResponseDetailsDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnResponseDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ProcessIdDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ReturnTokenDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.domain.enumeration.UpdateStatus;
import com.warehouse.logistics.domain.vo.ReturnToken;

public class DeliveryReturnDtoMapper {

    private final DeviceInformationDtoMapper deviceInformationDtoMapper;

    public DeliveryReturnDtoMapper(final DeviceInformationDtoMapper deviceInformationDtoMapper) {
        this.deviceInformationDtoMapper = deviceInformationDtoMapper;
    }

    public DeliveryReturnRequestDto map(final ShipmentReturnCommand command) {
        final List<DeliveryReturnDetailsDto> details = command.items().stream()
                .map(this::map)
                .toList();
        return new DeliveryReturnRequestDto(new ProcessIdDto(command.processId().value(), null), ProcessTypeDto.RETURN,
                deviceInformationDtoMapper.map(command.deviceInformation()), details);
    }

    public ShipmentReturnResult map(final DeliveryReturnResponseDto response) {
        final List<DeliveryReturnResponseDetailsDto> details = response.getDeliveryReturnResponseDetails() == null
                ? List.of()
                : response.getDeliveryReturnResponseDetails();
        return new ShipmentReturnResult(details.stream().map(this::map).toList());
    }

    private DeliveryReturnDetailsDto map(final ShipmentReturnItem item) {
        return new DeliveryReturnDetailsDto(
                item.trackingNumber(),
                DeliveryStatusDto.valueOf(item.deliveryStatus().name()),
                new DepartmentCodeDto(item.departmentCode().value()),
                new SupplierCodeDto(item.supplierCode().value()),
                item.returnToken() == null ? null : new ReturnTokenDto(item.returnToken().value()));
    }

    private ShipmentReturnDetail map(final DeliveryReturnResponseDetailsDto dto) {
        return new ShipmentReturnDetail(
                dto.getTrackingNumber(),
                dto.getNewTrackingNumber(),
                map(dto.getShipmentId()),
                map(dto.getNewShipmentId()),
                dto.getSupplierCode() == null ? null : new SupplierCode(dto.getSupplierCode().value()),
                dto.getDepartmentCode() == null ? null : new DepartmentCode(dto.getDepartmentCode().value()),
                dto.getDeliveryStatus() == null ? null : DeliveryStatus.valueOf(dto.getDeliveryStatus().name()),
                dto.getReturnToken() == null ? null : new ReturnToken(dto.getReturnToken().value()),
                dto.getUpdateStatus() == null ? null : UpdateStatus.valueOf(dto.getUpdateStatus().name()),
                dto.getErrorMessage());
    }

    private ShipmentId map(final ShipmentIdDto shipmentId) {
        return shipmentId == null ? null : new ShipmentId(shipmentId.value());
    }
}
