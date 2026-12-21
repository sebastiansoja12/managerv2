package com.warehouse.deliveryhandover.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;

public interface OperatorConfigurationServicePort {
    ReceiverPolicy getReceiverPolicy();

    ReceiverPolicy getReceiverPolicy(final ProcessId processId);
}
