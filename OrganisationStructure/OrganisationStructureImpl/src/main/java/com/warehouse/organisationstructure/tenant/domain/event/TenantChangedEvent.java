package com.warehouse.organisationstructure.tenant.domain.event;

import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

import java.time.Instant;

public class TenantChangedEvent implements TenantEvent {

    private final TenantSnapshot snapshot;
    private final Instant timestamp;

    public TenantChangedEvent(final TenantSnapshot snapshot, final Instant timestamp) {
        this.snapshot = snapshot;
        this.timestamp = timestamp;
    }

    @Override
    public TenantSnapshot getSnapshot() {
        return snapshot;
    }

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
