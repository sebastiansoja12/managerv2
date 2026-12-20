package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.SupplierCodeDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedDetailsDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedRequestDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedResponseDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedSuggestionDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;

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

    public ShipmentMissedResult map(final DeliveryMissedResponseDto response) {
        return new ShipmentMissedResult(response.suggestions().stream().map(this::map).toList());
    }

    private ShipmentMissedDetail map(final DeliveryMissedSuggestionDto suggestion) {
        return new ShipmentMissedDetail(suggestion.trackingNumber(), suggestion.deliveryAttemptNumber(),
                suggestion.maxDeliveryAttempts());
    }

    private DeliveryMissedDetailsDto map(final ShipmentMissedItem item) {
        return new DeliveryMissedDetailsDto(
                item.trackingNumber(),
                new DepartmentCodeDto(item.departmentCode().value()),
                new SupplierCodeDto(item.supplierCode().value()),
                DeliveryStatusDto.valueOf(item.deliveryStatus().name()));
    }
}
