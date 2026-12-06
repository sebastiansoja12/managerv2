package com.warehouse.terminal.infrastructure.adapter.primary;

import static org.mapstruct.factory.Mappers.getMapper;

import java.time.Clock;
import java.util.List;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.DeviceApiService;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DevicePair;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.service.DeviceGenericService;
import com.warehouse.terminal.domain.service.DevicePairService;
import com.warehouse.terminal.dto.DeviceAccessDto;
import com.warehouse.terminal.dto.DeviceIdDto;
import com.warehouse.terminal.infrastructure.adapter.primary.mapper.DeviceApiResponseMapper;
import com.warehouse.terminal.response.DeviceAuthenticationResponseDto;
import com.warehouse.terminal.response.DeviceInformationResponseDto;

public class DeviceServiceAdapter implements DeviceApiService {

    private final DevicePairService devicePairService;
    private final DeviceGenericService deviceGenericService;
    private final DeviceOwnerLookup deviceOwnerLookup;
    private final Clock clock;
    private final DeviceApiResponseMapper responseMapper = getMapper(DeviceApiResponseMapper.class);

    public DeviceServiceAdapter(final DevicePairService devicePairService,
                                final DeviceGenericService deviceGenericService,
                                final DeviceOwnerLookup deviceOwnerLookup,
                                final Clock clock) {
        this.devicePairService = devicePairService;
        this.deviceGenericService = deviceGenericService;
        this.deviceOwnerLookup = deviceOwnerLookup;
        this.clock = clock;
    }

    @Override
    public DeviceInformationResponseDto isDeviceValidByPairKey(final String pairKey) {
        return new DeviceInformationResponseDto(authenticateByPairKey(pairKey).value());
    }

    @Override
    public DeviceAuthenticationResponseDto authenticateByPairKey(final String pairKey) {
        if (pairKey == null || pairKey.isBlank()) {
            return DeviceAuthenticationResponseDto.invalid();
        }
        return this.devicePairService.findValidByPairKey(pairKey)
                .flatMap(devicePair -> this.deviceGenericService.findByDeviceIdForAuthentication(devicePair.getDeviceId())
                        .filter(device -> DeviceStatus.ACTIVE.equals(device.getStatus()))
                        .map(device -> authenticate(devicePair, device)))
                .orElseGet(DeviceAuthenticationResponseDto::invalid);
    }

    @Override
    public List<DeviceAccessDto> findAllAccess() {
        return this.deviceGenericService.findAll()
                .stream()
                .map(device -> this.responseMapper.toAccess(device,
                        this.devicePairService.findExistingByDeviceId(device.getDeviceId()).orElse(null),
                        this.clock.instant()))
                .toList();
    }

    @Override
    public boolean revokeAccess(final DeviceIdDto deviceId) {
        return this.devicePairService.revokePairing(new DeviceId(deviceId.value()));
    }

    @Override
    public void changeStatus(final DeviceIdDto deviceId, final String status) {
        this.deviceGenericService.updateStatus(new DeviceId(deviceId.value()), DeviceStatus.valueOf(status));
    }

    @Override
    public int retireAll() {
        final List<Device> devices = this.deviceGenericService.findAll();
        devices.forEach(device -> {
            this.devicePairService.revokePairing(device.getDeviceId());
            this.deviceGenericService.updateStatus(device.getDeviceId(), DeviceStatus.RETIRED);
        });
        return devices.size();
    }

    private DeviceAuthenticationResponseDto authenticate(final DevicePair devicePair, final Device device) {
        final OwnershipProfile ownership = device.getOwnership();
        final UserId userId = devicePair.activeOperator(this.clock.instant())
                .orElseGet(() -> ownership.isShared() ? null : ownership.getUserId());
        return this.responseMapper.toAuthenticationResponse(device, userId,
                this.deviceOwnerLookup.findUsername(ownership.getOperatorId(), userId).orElse(null),
                this.deviceOwnerLookup.findDepartmentId(ownership.getOperatorId(), ownership.getDepartmentCode())
                        .orElse(null));
    }
}
