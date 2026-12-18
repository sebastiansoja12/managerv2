package com.warehouse.deliverycollect.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliverycollect.domain.vo.PickupRequirements;

public interface SupplierConfigurationServicePort {
    PickupRequirements findPickupRequirements(final ProcessId processId);
}
