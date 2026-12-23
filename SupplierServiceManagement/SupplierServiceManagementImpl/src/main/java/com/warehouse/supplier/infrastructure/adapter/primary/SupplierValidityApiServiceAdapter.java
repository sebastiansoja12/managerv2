package com.warehouse.supplier.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.supplier.api.SupplierValidityApiService;
import com.warehouse.supplier.application.port.primary.DangerousGoodObserverPort;
import com.warehouse.supplier.application.port.primary.DriverLicenseObserverPort;

public class SupplierValidityApiServiceAdapter implements SupplierValidityApiService {

    private final DriverLicenseObserverPort driverLicenseObserverPort;

    private final DangerousGoodObserverPort dangerousGoodObserverPort;

    public SupplierValidityApiServiceAdapter(final DriverLicenseObserverPort driverLicenseObserverPort,
                                             final DangerousGoodObserverPort dangerousGoodObserverPort) {
        this.driverLicenseObserverPort = driverLicenseObserverPort;
        this.dangerousGoodObserverPort = dangerousGoodObserverPort;
    }

    @Override
    public int invalidateDriverLicenses(final TenantId tenantId) {
        return driverLicenseObserverPort.run(tenantId);
    }

    @Override
    public int invalidateDangerousGoodCertifications(final TenantId tenantId) {
        return dangerousGoodObserverPort.run(tenantId);
    }
}
