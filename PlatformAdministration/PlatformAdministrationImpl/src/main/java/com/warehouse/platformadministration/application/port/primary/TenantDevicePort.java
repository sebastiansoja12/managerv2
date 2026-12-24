package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.domain.vo.TenantApiKey;
import com.warehouse.platformadministration.domain.vo.TenantDevice;

import java.util.List;

public interface TenantDevicePort {

    List<TenantDevice> findDevices(final TenantId tenantId);

    void revokeDevice(final TenantId tenantId, final String deviceId);

    void changeDeviceStatus(final TenantId tenantId, final String deviceId, final String status);

    List<TenantApiKey> findApiKeys(final TenantId tenantId);

    void revokeApiKey(final TenantId tenantId, final UserId userId);
}
