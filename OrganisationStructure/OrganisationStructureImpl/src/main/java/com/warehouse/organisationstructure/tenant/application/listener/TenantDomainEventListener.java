package com.warehouse.organisationstructure.tenant.application.listener;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.domain.event.TenantCreatedEvent;
import com.warehouse.organisationstructure.tenant.application.port.secondary.*;
import com.warehouse.organisationstructure.tenant.application.service.TenantConfigurationResolver;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPort;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class TenantDomainEventListener {

    private final TenantDepartmentNotifyPort tenantDepartmentNotifyPort;
    private final TenantGeocodingConfigurationEventServicePort tenantGeocodingConfigurationEventServicePort;
    private final TenantConfigurationEventServicePort tenantConfigurationEventServicePort;
    private final TenantUserNotifyPort tenantUserNotifyPort;
    private final TenantPort tenantPort;
    private final TenantContextServicePort tenantContextServicePort;
    private final TenantConfigurationResolver tenantConfigurationResolver;

    public TenantDomainEventListener(
            final TenantDepartmentNotifyPort tenantDepartmentNotifyPort,
            final TenantGeocodingConfigurationEventServicePort tenantGeocodingConfigurationEventServicePort,
            final TenantConfigurationEventServicePort tenantConfigurationEventServicePort,
            final TenantUserNotifyPort tenantUserNotifyPort,
            final TenantPort tenantPort,
            final TenantContextServicePort tenantContextServicePort,
            final TenantConfigurationResolver tenantConfigurationResolver) {
        this.tenantDepartmentNotifyPort = tenantDepartmentNotifyPort;
        this.tenantGeocodingConfigurationEventServicePort = tenantGeocodingConfigurationEventServicePort;
        this.tenantConfigurationEventServicePort = tenantConfigurationEventServicePort;
        this.tenantUserNotifyPort = tenantUserNotifyPort;
        this.tenantPort = tenantPort;
        this.tenantContextServicePort = tenantContextServicePort;
        this.tenantConfigurationResolver = tenantConfigurationResolver;
    }

    @EventListener
    public void handle(final TenantCreatedEvent event) {
        final TenantSnapshot snapshot = event.getSnapshot();
        tenantContextServicePort.runInContext(
                snapshot.tenantId(),
                () -> provisionTenant(snapshot, event.getTimestamp())
        );
    }

    private void provisionTenant(final TenantSnapshot snapshot, final Instant timestamp) {
        final UserId userId = tenantUserNotifyPort.notifyTenantCreated(
                snapshot,
                reservedUserId -> tenantContextServicePort.runInContext(
                        snapshot.tenantId(),
                        reservedUserId,
                        () -> {
                            tenantGeocodingConfigurationEventServicePort.publishTenantCreated(snapshot, timestamp);
                            tenantDepartmentNotifyPort.notifyTenantCreated(snapshot, reservedUserId);
                        }
                )
        );
        tenantPort.assignRegisteringUser(snapshot.tenantId(), userId);
        tenantContextServicePort.runInContext(
                snapshot.tenantId(),
                userId,
                () -> tenantConfigurationEventServicePort.publishTenantCreated(snapshot,
                        tenantConfigurationResolver.resolve(snapshot), timestamp)
        );
    }
}
