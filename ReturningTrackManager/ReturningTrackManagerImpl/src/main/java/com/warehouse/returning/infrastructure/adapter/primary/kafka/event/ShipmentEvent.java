package com.warehouse.returning.infrastructure.adapter.primary.kafka.event;

import java.time.Instant;

import com.warehouse.returning.domain.vo.TenantId;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.domain.vo.UserId;

@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class ShipmentEvent {

    private final ShipmentSnapshot snapshot;
    private final Instant timestamp;
    private final UserId userId;
    private final TenantId tenantId;

    protected ShipmentEvent(final ShipmentSnapshot snapshot,
                            final Instant timestamp,
                            final UserId userId,
                            final TenantId tenantId) {
        this.snapshot = snapshot;
        this.timestamp = timestamp;
        this.userId = userId;
        this.tenantId = tenantId;
    }

    public ShipmentSnapshot snapshot() {
        return snapshot;
    }

    public Instant timestamp() {
        return timestamp;
    }

    public UserId userId() {
        return userId;
    }

    public TenantId tenantId() {
        return tenantId;
    }

    public ShipmentId shipmentId() {
        return this.snapshot.shipmentId();
    }
}
