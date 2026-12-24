package com.warehouse.organisationstructure.tenant.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;

public record TenantState(TenantId tenantId,
                            UserId registeringUserId,
                            TenantDetails details,
                            TenantProvisioningDetails provisioningDetails,
                            TenantStatus status,
                            Instant createdAt,
                            Instant updatedAt) {
}
