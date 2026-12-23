package com.warehouse.returning.infrastructure.adapter.primary.kafka.event;

import com.warehouse.returning.domain.vo.TenantId;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.domain.vo.UserId;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ShipmentReturnCanceled extends ShipmentEvent {

    private ShipmentId shipmentId;

    @JsonCreator
    public ShipmentReturnCanceled(@JsonProperty("payload") @JsonAlias("snapshot") final ShipmentSnapshot snapshot,
                                  @JsonProperty("timestamp") final Instant timestamp,
                                  @JsonProperty("userId") final UserId userId,
                                  @JsonProperty("tenantId") final TenantId tenantId,
                                  @JsonProperty("shipmentId") final ShipmentId shipmentId) {
        super(snapshot, timestamp, userId, tenantId);
        this.shipmentId = shipmentId != null || snapshot == null ? shipmentId : snapshot.shipmentId();
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }
}
