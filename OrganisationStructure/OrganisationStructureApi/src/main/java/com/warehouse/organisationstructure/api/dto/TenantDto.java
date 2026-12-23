package com.warehouse.organisationstructure.api.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.identificator.UserId;

public record TenantDto(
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
        TenantConfigurationDto configuration,
        TenantStatusDto status,
        Instant createdAt,
        Instant updatedAt
) {
}
