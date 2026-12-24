package com.warehouse.organisationstructure.tenant.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;

import java.time.Instant;
import java.time.LocalDate;

public record TenantSnapshot(
        TenantId tenantId,
        UserId registeringUserId,
        TaxId taxId,
        boolean supportsLockers,
        boolean supportsInternationalShipping,
        boolean supportsCashOnDelivery,
        String contactPhone,
        String contactEmail,
        String companyName,
        LocalDate contractStartDate,
        LocalDate contractEndDate,
        LocalDate foundedDate,
        TenantProvisioningDetails provisioningDetails,
        TenantStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
