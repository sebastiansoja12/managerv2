package com.warehouse.organisationstructure.tenant.domain.event;

import com.warehouse.eventoutbox.domain.model.DomainEvent;

import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

import java.time.Instant;

public interface TenantEvent extends DomainEvent {

    TenantSnapshot getSnapshot();

    Instant getTimestamp();
}
