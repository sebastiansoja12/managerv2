package com.warehouse.mail.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.mail.application.port.secondary.ShipmentNotificationPolicyPort;
import com.warehouse.mail.domain.vo.ShipmentNotificationPolicy;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationConfigurationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TenantShipmentNotificationPolicyAdapter implements ShipmentNotificationPolicyPort {

    private static final Logger log = LoggerFactory.getLogger(TenantShipmentNotificationPolicyAdapter.class);

    private final TenantConfigurationApiService tenantConfigurationApiService;

    public TenantShipmentNotificationPolicyAdapter(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    @Override
    public ShipmentNotificationPolicy policyFor(final TenantId tenantId) {
        if (tenantId == null) {
            log.debug("Shipment event carries no tenant, e-mails are not restricted");
            return ShipmentNotificationPolicy.unrestricted();
        }
        final ShipmentNotificationConfigurationDto configuration =
                tenantConfigurationApiService.getShipmentNotificationConfiguration(tenantId);
        return new ShipmentNotificationPolicy(
                configuration.shouldSendEmailToRecipient(configuration.notifyRecipientOnCreated()),
                configuration.shouldSendEmailToRecipient(configuration.notifyRecipientOnDispatched()),
                configuration.shouldSendEmailToRecipient(configuration.notifyRecipientOnDelivered()),
                configuration.notifySenderOnException());
    }
}
