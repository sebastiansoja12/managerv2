package com.warehouse.platformadministration.infrastructure.adapter.primary.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record TenantDataExportResponse(String format,
                                         Instant exportedAt,
                                         String exportedBy,
                                         Tenant tenant,
                                         List<TenantUserResponse> users,
                                         List<TenantDepartmentResponse> departments,
                                         List<TenantCourierResponse> couriers,
                                         List<TenantDeviceResponse> devices,
                                         List<TenantApiKeyResponse> apiKeys,
                                         Map<String, Object> shipmentSettings,
                                         List<PlatformAuditEntryResponse> auditLog) {

    public static final String FORMAT = "managerv2.tenant-export.v1";

    public record Tenant(Long tenantId,
                           String companyName,
                           String taxId,
                           String contactEmail,
                           String contactPhone,
                           LocalDate contractStartDate,
                           LocalDate contractEndDate,
                           LocalDate foundedDate,
                           String status,
                           Instant createdAt) {
    }
}
