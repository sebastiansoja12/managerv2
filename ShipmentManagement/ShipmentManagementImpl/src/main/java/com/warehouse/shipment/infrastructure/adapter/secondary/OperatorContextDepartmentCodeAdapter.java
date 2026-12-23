package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.shipment.application.port.secondary.CurrentDepartmentCodePort;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;

import java.util.Optional;

public class OperatorContextDepartmentCodeAdapter implements CurrentDepartmentCodePort {

    private final TenantContextProvider operatorContextProvider;
    private final DepartmentServicePort departmentServicePort;

    public OperatorContextDepartmentCodeAdapter(final TenantContextProvider operatorContextProvider,
                                                final DepartmentServicePort departmentServicePort) {
        this.operatorContextProvider = operatorContextProvider;
        this.departmentServicePort = departmentServicePort;
    }

    @Override
    public Optional<DepartmentCode> currentDepartmentCode() {
        return operatorContextProvider.currentContext()
                .map(TenantDetails::departmentId)
                .map(departmentServicePort::getDepartmentCode);
    }
}
