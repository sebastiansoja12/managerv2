package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import com.warehouse.auth.TenantUserEventPublisher;
import com.warehouse.auth.event.TenantCreatedEvent;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantUserNotifyPort;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.mapper.TenantUserNotifyMapper;


public class TenantUserNotifyAdapter implements TenantUserNotifyPort {

    private final TenantUserEventPublisher eventPublisher;

    public TenantUserNotifyAdapter(final TenantUserEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public UserId notifyTenantCreated(final TenantSnapshot snapshot, final Consumer<UserId> beforeUserCreated) {
        final AtomicReference<UserId> userCreatedId = new AtomicReference<>();
        final TenantCreatedEvent event = TenantUserNotifyMapper.toEvent(
                snapshot,
                beforeUserCreated,
                userCreatedId::set
        );
        eventPublisher.sendEvent(event);
        final UserId userId = userCreatedId.get();
        if (userId == null) {
            throw new IllegalStateException("Tenant admin user was not created");
        }
        return userId;
    }
}
