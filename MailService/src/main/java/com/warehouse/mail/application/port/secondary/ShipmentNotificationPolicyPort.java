package com.warehouse.mail.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.mail.domain.vo.ShipmentNotificationPolicy;

public interface ShipmentNotificationPolicyPort {
    ShipmentNotificationPolicy policyFor(final TenantId operatorId);
}
