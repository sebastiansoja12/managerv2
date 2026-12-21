package com.warehouse.deliverymissed.application.port.secondary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.ProcessId;

public interface SupplierConfigurationServicePort {
    int getMaxDeliveryAttempts(final ProcessId processId, final ProcessType processType);
}
