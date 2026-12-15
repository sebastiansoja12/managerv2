package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.SupplierCodeDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedDetailsDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedRequestDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedItem;

public class DeliveryMissedDtoMapper {

    private final DeviceInformationDtoMapper deviceInformationDtoMapper;

    public DeliveryMissedDtoMapper(final DeviceInformationDtoMapper deviceInformationDtoMapper) {
        this.deviceInformationDtoMapper = deviceInformationDtoMapper;
    }

    public DeliveryMissedRequestDto map(final ShipmentMissedCommand command) {
        return new DeliveryMissedRequestDto(command.processId(), null,
                command.items().stream().map(this::map).toList(),
                deviceInformationDtoMapper.map(command.deviceInformation()));
    }

    private DeliveryMissedDetailsDto map(final ShipmentMissedItem item) {
        return new DeliveryMissedDetailsDto(
                item.trackingNumber(),
                new DepartmentCodeDto(item.departmentCode().value()),
                new SupplierCodeDto(item.supplierCode().value()),
                DeliveryStatusDto.valueOf(item.deliveryStatus().name()));
    }
}
