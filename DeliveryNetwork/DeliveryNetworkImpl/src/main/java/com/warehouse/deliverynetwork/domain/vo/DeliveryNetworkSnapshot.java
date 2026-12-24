package com.warehouse.deliverynetwork.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;

import java.util.Objects;
import java.util.Set;

public record DeliveryNetworkSnapshot(
        TenantId tenantId,
        Set<DepartmentConnection> connections) {

    public DeliveryNetworkSnapshot {
        Objects.requireNonNull(tenantId, "Tenant ID cannot be null");
        Objects.requireNonNull(connections, "Connections cannot be null");
        connections = Set.copyOf(connections);
    }
}
