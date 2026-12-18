package com.warehouse.deliveryhandover.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.domain.vo.SupplierConfigRequirements;

public interface SupplierConfigurationServicePort {
    SupplierConfigRequirements getSupplierConfigRequirements(final ProcessId processId);
}
