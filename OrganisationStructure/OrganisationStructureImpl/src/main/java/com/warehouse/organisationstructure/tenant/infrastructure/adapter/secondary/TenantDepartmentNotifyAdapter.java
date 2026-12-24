package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import org.springframework.context.ApplicationEventPublisher;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.department.api.event.TenantInitialDepartmentCreateEvent;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantDepartmentNotifyPort;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.mapper.TenantDepartmentNotifyMapper;

public class TenantDepartmentNotifyAdapter implements TenantDepartmentNotifyPort {

    private final ApplicationEventPublisher eventPublisher;

    public TenantDepartmentNotifyAdapter(final ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void notifyTenantCreated(final TenantSnapshot snapshot, final UserId adminUserId) {
        final TenantInitialDepartmentCreateEvent event = TenantDepartmentNotifyMapper.toEvent(snapshot, adminUserId);
        eventPublisher.publishEvent(event);
    }
}
