package com.warehouse.deliveryhandover.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;

public interface OperatorConfigurationServicePort {
    boolean isHandoverTokenRequired();

    boolean isHandoverTokenRequired(final ProcessId processId);
}
