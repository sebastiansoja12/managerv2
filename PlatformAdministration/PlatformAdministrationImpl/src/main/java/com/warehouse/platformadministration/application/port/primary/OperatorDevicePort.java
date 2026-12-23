package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.domain.vo.OperatorApiKey;
import com.warehouse.platformadministration.domain.vo.OperatorDevice;

import java.util.List;

public interface OperatorDevicePort {

    List<OperatorDevice> findDevices(final TenantId operatorId);

    void revokeDevice(final TenantId operatorId, final String deviceId);

    void changeDeviceStatus(final TenantId operatorId, final String deviceId, final String status);

    List<OperatorApiKey> findApiKeys(final TenantId operatorId);

    void revokeApiKey(final TenantId operatorId, final UserId userId);
}
