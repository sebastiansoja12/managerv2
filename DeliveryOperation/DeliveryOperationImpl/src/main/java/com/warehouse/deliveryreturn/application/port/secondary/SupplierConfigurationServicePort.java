package com.warehouse.deliveryreturn.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;

public interface SupplierConfigurationServicePort {
    boolean isDepartmentCodeCopiedFromDevice(final ProcessId processId);
}
