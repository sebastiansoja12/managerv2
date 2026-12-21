package com.warehouse.deliveryhandover.application.port.primary;

import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;

public interface HandoverRequirementsPort {
    ReceiverPolicy getReceiverPolicy();
}
