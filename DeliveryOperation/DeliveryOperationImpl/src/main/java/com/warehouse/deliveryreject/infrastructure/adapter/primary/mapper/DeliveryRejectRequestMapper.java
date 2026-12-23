package com.warehouse.deliveryreject.infrastructure.adapter.primary.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.delivery.dto.*;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectDetails;
import com.warehouse.deliveryreject.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.deliveryreject.dto.DeliveryRejectDetailsDto;
import com.warehouse.deliveryreject.dto.request.DeliveryRejectRequestDto;
import com.warehouse.terminal.DeviceInformation;

@Mapper
public interface DeliveryRejectRequestMapper {

    default DeliveryRejectRequest map(final DeliveryRejectRequestDto deliveryRejectRequest) {
        final List<DeliveryRejectDetails> deliveryRejectDetails = map(deliveryRejectRequest.getDeliveryRejectDetails());
        final DeviceInformation deviceInformation = map(deliveryRejectRequest.getDeviceInformation());
        final ProcessId processId = deliveryRejectRequest.getProcessId() == null
                ? null
                : new ProcessId(deliveryRejectRequest.getProcessId());
        return new DeliveryRejectRequest(processId, deliveryRejectDetails, deviceInformation);
    }

    List<DeliveryRejectDetails> map(final List<DeliveryRejectDetailsDto> deliveryRejectDetails);

    @Mapping(target = "username", source = "username.value")
    @Mapping(target = "version", source = "version.value")
    @Mapping(target = "updateRequired", ignore = true)
    DeviceInformation map(final DeviceInformationDto deviceInformation);

    default DeviceId map(final DeviceIdDto deviceId) {
        return new DeviceId(deviceId.value());
    }

    String map(final VersionDto value);

    String map(final UsernameDto username);

}
