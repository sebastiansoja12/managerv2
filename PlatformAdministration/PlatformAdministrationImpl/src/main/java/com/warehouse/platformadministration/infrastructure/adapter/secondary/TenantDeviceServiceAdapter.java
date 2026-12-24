package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.DeviceApiService;
import com.warehouse.terminal.dto.DeviceAccessDto;
import com.warehouse.terminal.dto.DeviceIdDto;
import com.warehouse.platformadministration.application.port.secondary.TenantDeviceServicePort;
import com.warehouse.platformadministration.domain.vo.TenantDevice;
import com.warehouse.platformadministration.domain.vo.TenantScope;

import java.util.List;

public class TenantDeviceServiceAdapter implements TenantDeviceServicePort {

    private final DeviceApiService deviceApiService;

    private final TenantScopeExecutor tenantScopeExecutor;

    public TenantDeviceServiceAdapter(final DeviceApiService deviceApiService,
                                        final TenantScopeExecutor tenantScopeExecutor) {
        this.deviceApiService = deviceApiService;
        this.tenantScopeExecutor = tenantScopeExecutor;
    }

    @Override
    public List<TenantDevice> findAll(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, () -> deviceApiService.findAllAccess()
                .stream()
                .map(TenantDeviceServiceAdapter::toDevice)
                .toList());
    }

    @Override
    public boolean revoke(final TenantScope tenantScope, final String deviceId) {
        return tenantScopeExecutor.execute(tenantScope,
                () -> deviceApiService.revokeAccess(new DeviceIdDto(deviceId)));
    }

    @Override
    public void changeStatus(final TenantScope tenantScope, final String deviceId, final String status) {
        tenantScopeExecutor.execute(tenantScope, () -> {
            deviceApiService.changeStatus(new DeviceIdDto(deviceId), status);
            return null;
        });
    }

    @Override
    public int retireAll(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, deviceApiService::retireAll);
    }

    static TenantDevice toDevice(final DeviceAccessDto device) {
        return new TenantDevice(device.deviceId(), device.deviceType(), device.status(),
                device.userId() != null ? new UserId(device.userId()) : null,
                device.departmentCode() != null ? new DepartmentCode(device.departmentCode()) : null,
                device.version(), device.lastUpdate(), device.paired(), device.pairKeyExpiresAt(),
                device.lastLoginAt());
    }
}
