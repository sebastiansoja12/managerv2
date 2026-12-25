package com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.snapshot.ShipmentEventData;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class ShipmentChangedIntegrationEvent extends TenantAwareContext {

    private final ShipmentEventData payload;
    private final String eventType;

    private final UUID eventId;

    @JsonCreator
    public ShipmentChangedIntegrationEvent(
            @JsonProperty("payload") final ShipmentEventData payload,
            @JsonProperty("eventType") final String eventType,
            @JsonProperty("eventId") final UUID eventId,
            @JsonProperty("tenantId") final TenantId tenantId,
            @JsonProperty("departmentId") final DepartmentId departmentId,
            @JsonProperty("userId") final UserId userId) {
        super(userId, departmentId, tenantId);
        this.payload = payload;
        this.eventType = eventType;
        this.eventId = eventId;
    }

    public ShipmentEventData payload() {
        return payload;
    }

    public String eventType() {
        return eventType;
    }

    public UUID eventId() {
        return eventId;
    }
}
