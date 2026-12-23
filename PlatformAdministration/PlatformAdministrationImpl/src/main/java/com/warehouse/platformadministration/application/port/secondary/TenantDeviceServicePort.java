package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.vo.TenantDevice;
import com.warehouse.platformadministration.domain.vo.TenantScope;

import java.util.List;

public interface TenantDeviceServicePort {

    List<TenantDevice> findAll(final TenantScope tenantScope);

    boolean revoke(final TenantScope tenantScope, final String deviceId);

    void changeStatus(final TenantScope tenantScope, final String deviceId, final String status);

    int retireAll(final TenantScope tenantScope);
}
