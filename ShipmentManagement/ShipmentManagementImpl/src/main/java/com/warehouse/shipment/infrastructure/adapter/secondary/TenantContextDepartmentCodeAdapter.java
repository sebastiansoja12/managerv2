package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.shipment.application.port.secondary.CurrentDepartmentCodePort;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;

import java.util.Optional;

public class TenantContextDepartmentCodeAdapter implements CurrentDepartmentCodePort {

    private final TenantContextProvider tenantContextProvider;
    private final DepartmentServicePort departmentServicePort;

    public TenantContextDepartmentCodeAdapter(final TenantContextProvider tenantContextProvider,
                                                final DepartmentServicePort departmentServicePort) {
        this.tenantContextProvider = tenantContextProvider;
        this.departmentServicePort = departmentServicePort;
    }

    @Override
    public Optional<DepartmentCode> currentDepartmentCode() {
        return tenantContextProvider.currentContext()
                .map(TenantDetails::departmentId)
                .map(departmentServicePort::getDepartmentCode);
    }
}
