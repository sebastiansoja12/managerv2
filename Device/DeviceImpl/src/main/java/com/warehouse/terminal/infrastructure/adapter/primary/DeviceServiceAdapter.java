package com.warehouse.terminal.infrastructure.adapter.primary;

import static org.mapstruct.factory.Mappers.getMapper;

import java.time.Clock;
import java.util.List;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.DeviceApiService;
import com.warehouse.terminal.application.port.primary.DeviceAccessPort;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.dto.DeviceAccessDto;
import com.warehouse.terminal.dto.DeviceIdDto;
import com.warehouse.terminal.infrastructure.adapter.primary.mapper.DeviceApiResponseMapper;
import com.warehouse.terminal.response.DeviceAuthenticationResponseDto;
import com.warehouse.terminal.response.DeviceInformationResponseDto;

public class DeviceServiceAdapter implements DeviceApiService {

    private final DeviceAccessPort deviceAccessPort;
    private final Clock clock;
    private final DeviceApiResponseMapper responseMapper = getMapper(DeviceApiResponseMapper.class);

    public DeviceServiceAdapter(final DeviceAccessPort deviceAccessPort, final Clock clock) {
        this.deviceAccessPort = deviceAccessPort;
        this.clock = clock;
    }

    @Override
    public DeviceInformationResponseDto isDeviceValidByPairKey(final String pairKey) {
        return new DeviceInformationResponseDto(authenticateByPairKey(pairKey).value());
    }

    @Override
    public DeviceAuthenticationResponseDto authenticateByPairKey(final String pairKey) {
        return this.deviceAccessPort.authenticateByPairKey(pairKey)
                .map(authentication -> this.responseMapper.toAuthenticationResponse(authentication.device(),
                        authentication.userId(), authentication.username(), authentication.departmentId()))
                .orElseGet(DeviceAuthenticationResponseDto::invalid);
    }

    @Override
    public List<DeviceAccessDto> findAllAccess() {
        return this.deviceAccessPort.findAllAccess()
                .stream()
                .map(access -> this.responseMapper.toAccess(access.device(), access.devicePair(), this.clock.instant()))
                .toList();
    }

    @Override
    public boolean revokeAccess(final DeviceIdDto deviceId) {
        return this.deviceAccessPort.revokeAccess(new DeviceId(deviceId.value()));
    }

    @Override
    public void changeStatus(final DeviceIdDto deviceId, final String status) {
        this.deviceAccessPort.changeStatus(new DeviceId(deviceId.value()), DeviceStatus.valueOf(status));
    }

    @Override
    public int retireAll() {
        return this.deviceAccessPort.retireAll();
    }
}
