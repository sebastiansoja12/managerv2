package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.secondary.TenantJobServicePort;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;
import com.warehouse.supplier.api.SupplierValidityApiService;

public class DangerousGoodValidationJobServiceAdapter implements TenantJobServicePort {

    private final SupplierValidityApiService supplierValidityApiService;

    public DangerousGoodValidationJobServiceAdapter(final SupplierValidityApiService supplierValidityApiService) {
        this.supplierValidityApiService = supplierValidityApiService;
    }

    @Override
    public TenantJobType jobType() {
        return TenantJobType.DANGEROUS_GOOD_CERTIFICATION_VALIDATION;
    }

    @Override
    public TenantJobRun run(final TenantId tenantId) {
        return new TenantJobRun(jobType(), false,
                supplierValidityApiService.invalidateDangerousGoodCertifications(tenantId), null);
    }
}
