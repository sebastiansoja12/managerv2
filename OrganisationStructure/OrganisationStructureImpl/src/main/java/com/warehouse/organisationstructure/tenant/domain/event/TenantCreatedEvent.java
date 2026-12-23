package com.warehouse.organisationstructure.tenant.domain.event;

import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

import java.time.Instant;

public class TenantCreatedEvent extends TenantChangedEvent implements TenantEvent {

    public TenantCreatedEvent(final TenantSnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
