package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.DeviceIdDto;
import com.warehouse.delivery.dto.DeviceInformationDto;
import com.warehouse.delivery.dto.DeviceTypeDto;
import com.warehouse.delivery.dto.DeviceUserTypeDto;
import com.warehouse.delivery.dto.UsernameDto;
import com.warehouse.delivery.dto.VersionDto;
import com.warehouse.terminal.DeviceInformation;

public class DeviceInformationDtoMapper {

    public DeviceInformationDto map(final DeviceInformation deviceInformation) {
        return new DeviceInformationDto(
                new DeviceIdDto(deviceInformation.getDeviceId().value()),
                new DepartmentCodeDto(deviceInformation.getDepartmentCode().value()),
                new VersionDto(deviceInformation.getVersion()),
                new UsernameDto(deviceInformation.getUsername()),
                DeviceUserTypeDto.valueOf(deviceInformation.getDeviceUserType().name()),
                DeviceTypeDto.valueOf(deviceInformation.getDeviceType().name()));
    }
}
