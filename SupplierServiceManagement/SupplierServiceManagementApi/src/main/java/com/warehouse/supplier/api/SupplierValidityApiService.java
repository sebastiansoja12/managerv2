package com.warehouse.supplier.api;

import com.warehouse.commonassets.identificator.TenantId;

public interface SupplierValidityApiService {

    int invalidateDriverLicenses(final TenantId operatorId);

    int invalidateDangerousGoodCertifications(final TenantId operatorId);
}
