package com.warehouse.platformadministration.domain.model;

import com.warehouse.platformadministration.domain.vo.TenantApiKey;
import com.warehouse.platformadministration.domain.vo.TenantCourier;
import com.warehouse.platformadministration.domain.vo.TenantDepartment;
import com.warehouse.platformadministration.domain.vo.TenantDevice;
import com.warehouse.platformadministration.domain.vo.TenantProfile;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;
import com.warehouse.platformadministration.domain.vo.TenantUser;

import java.time.Instant;
import java.util.List;

public record TenantDataExport(Instant exportedAt,
                                 String exportedBy,
                                 TenantProfile tenant,
                                 List<TenantUser> users,
                                 List<TenantDepartment> departments,
                                 List<TenantCourier> couriers,
                                 List<TenantDevice> devices,
                                 List<TenantApiKey> apiKeys,
                                 TenantShipmentSettings shipmentSettings,
                                 List<PlatformAuditEntry> auditLog) {
}
