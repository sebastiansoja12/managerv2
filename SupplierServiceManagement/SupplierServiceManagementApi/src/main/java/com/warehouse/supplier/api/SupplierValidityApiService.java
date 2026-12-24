package com.warehouse.supplier.api;

import com.warehouse.commonassets.identificator.TenantId;

public interface SupplierValidityApiService {

    int invalidateDriverLicenses(final TenantId tenantId);

    int invalidateDangerousGoodCertifications(final TenantId tenantId);
}
