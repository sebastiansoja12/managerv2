package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface ImpersonationConsentNotificationServicePort {

    void notifyConsentsChanged(final TenantId operatorId);
}
