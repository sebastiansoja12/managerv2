package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import java.util.List;

import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.ProcessTypeDto;
import com.warehouse.deliveryreject.dto.DeliveryRejectDetailsDto;
import com.warehouse.deliveryreject.dto.RejectReasonDto;
import com.warehouse.deliveryreject.dto.SupplierCodeDto;
import com.warehouse.deliveryreject.dto.request.DeliveryRejectRequestDto;
import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectItem;

public class DeliveryRejectRequestMapper {

    private final DeviceInformationDtoMapper deviceInformationDtoMapper;

    public DeliveryRejectRequestMapper(final DeviceInformationDtoMapper deviceInformationDtoMapper) {
        this.deviceInformationDtoMapper = deviceInformationDtoMapper;
    }

    public DeliveryRejectRequestDto map(final DeliveryRejectRequest command) {
        final List<DeliveryRejectDetailsDto> details = command.items().stream()
                .map(this::map)
                .toList();
        return new DeliveryRejectRequestDto(details, deviceInformationDtoMapper.map(command.deviceInformation()),
                ProcessTypeDto.REJECT, command.processId().value());
    }

    private DeliveryRejectDetailsDto map(final ShipmentRejectItem item) {
        return new DeliveryRejectDetailsDto(
                item.trackingNumber(),
                new DepartmentCodeDto(item.departmentCode().value()),
                new SupplierCodeDto(item.supplierCode().value()),
                DeliveryStatusDto.valueOf(item.deliveryStatus().name()),
                new RejectReasonDto(item.rejectReason().value()));
    }
}
