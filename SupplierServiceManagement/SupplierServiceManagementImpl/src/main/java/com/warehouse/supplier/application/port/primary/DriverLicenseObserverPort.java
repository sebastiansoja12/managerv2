package com.warehouse.supplier.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;

public interface DriverLicenseObserverPort {
    void run();

    int run(final TenantId operatorId);
}
