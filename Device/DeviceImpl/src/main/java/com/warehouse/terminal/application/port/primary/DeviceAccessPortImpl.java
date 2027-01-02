package com.warehouse.terminal.application.port.primary;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.application.port.primary.result.DeviceAccess;
import com.warehouse.terminal.application.port.primary.result.DeviceAuthentication;
import com.warehouse.terminal.application.service.DeviceGenericService;
import com.warehouse.terminal.application.service.DeviceOwnerLookup;
import com.warehouse.terminal.application.service.DevicePairService;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DevicePair;

public class DeviceAccessPortImpl implements DeviceAccessPort {

    private final DevicePairService devicePairService;
    private final DeviceGenericService deviceGenericService;
    private final DeviceOwnerLookup deviceOwnerLookup;
    private final Clock clock;

    public DeviceAccessPortImpl(final DevicePairService devicePairService,
                                final DeviceGenericService deviceGenericService,
                                final DeviceOwnerLookup deviceOwnerLookup,
                                final Clock clock) {
        this.devicePairService = devicePairService;
        this.deviceGenericService = deviceGenericService;
        this.deviceOwnerLookup = deviceOwnerLookup;
        this.clock = clock;
    }

    @Override
    public Optional<DeviceAuthentication> authenticateByPairKey(final String pairKey) {
        if (pairKey == null || pairKey.isBlank()) {
            return Optional.empty();
        }
        return this.devicePairService.findValidByPairKey(pairKey)
                .flatMap(devicePair -> this.deviceGenericService.findByDeviceIdForAuthentication(devicePair.deviceId())
                        .filter(device -> DeviceStatus.ACTIVE.equals(device.status()))
                        .map(device -> authenticate(devicePair, device)));
    }

    @Override
    public List<DeviceAccess> findAllAccess() {
        return this.deviceGenericService.findAll()
                .stream()
                .map(device -> new DeviceAccess(device,
                        this.devicePairService.findExistingByDeviceId(device.deviceId()).orElse(null)))
                .toList();
    }

    @Override
    public boolean revokeAccess(final DeviceId deviceId) {
        return this.devicePairService.revokePairing(deviceId);
    }

    @Override
    public void changeStatus(final DeviceId deviceId, final DeviceStatus status) {
        this.deviceGenericService.updateStatus(deviceId, status);
    }

    @Override
    public int retireAll() {
        final List<Device> devices = this.deviceGenericService.findAll();
        devices.forEach(device -> {
            this.devicePairService.revokePairing(device.deviceId());
            this.deviceGenericService.updateStatus(device.deviceId(), DeviceStatus.RETIRED);
        });
        return devices.size();
    }

    private DeviceAuthentication authenticate(final DevicePair devicePair, final Device device) {
        final UserId userId = devicePair.activeOperator(this.clock.instant())
                .orElseGet(() -> device.isShared() ? null : device.userId());
        return new DeviceAuthentication(device, userId,
                this.deviceOwnerLookup.findUsername(device.tenantId(), userId).orElse(null),
                this.deviceOwnerLookup.findDepartmentId(device.tenantId(), device.departmentCode()).orElse(null));
    }
}
