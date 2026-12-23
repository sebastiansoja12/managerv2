package com.warehouse.organisationstructure.subscription.application.port.primary.command;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;

public record AssignStarterSubscriptionCommand(TenantId operatorId, Instant operatorCreatedAt) {
}
