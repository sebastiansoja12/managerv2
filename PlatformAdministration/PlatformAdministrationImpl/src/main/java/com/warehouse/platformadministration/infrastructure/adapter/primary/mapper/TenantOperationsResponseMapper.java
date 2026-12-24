package com.warehouse.platformadministration.infrastructure.adapter.primary.mapper;

import com.warehouse.platformadministration.domain.model.TenantDataErasure;
import com.warehouse.platformadministration.domain.model.TenantDataExport;
import com.warehouse.platformadministration.domain.model.TenantOnboarding;
import com.warehouse.platformadministration.domain.vo.TenantApiKey;
import com.warehouse.platformadministration.domain.vo.TenantDevice;
import com.warehouse.platformadministration.domain.vo.TenantProfile;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantApiKeyResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantDataErasureResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantDataExportResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantDeviceResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantOnboardingResponse;

public final class TenantOperationsResponseMapper {

    private TenantOperationsResponseMapper() {
    }

    public static TenantOnboardingResponse toResponse(final TenantOnboarding onboarding) {
        return new TenantOnboardingResponse(onboarding.tenantId().value(), onboarding.completedSteps(),
                onboarding.steps().size(), onboarding.complete(), onboarding.steps()
                .stream()
                .map(step -> new TenantOnboardingResponse.Step(step.type().name(), step.completed(), step.count()))
                .toList());
    }

    public static TenantDeviceResponse toResponse(final TenantDevice device) {
        return new TenantDeviceResponse(device.deviceId(), device.deviceType(), device.status(),
                device.userId() != null ? device.userId().value() : null,
                device.departmentCode() != null ? device.departmentCode().getValue() : null, device.version(),
                device.lastUpdate(), device.paired(), device.pairKeyExpiresAt(), device.lastLoginAt());
    }

    public static TenantApiKeyResponse toResponse(final TenantApiKey apiKey) {
        return new TenantApiKeyResponse(apiKey.userId().value(), apiKey.username(), apiKey.firstName(),
                apiKey.lastName(), apiKey.role(),
                apiKey.departmentCode() != null ? apiKey.departmentCode().getValue() : null);
    }

    public static TenantDataErasureResponse toResponse(final TenantDataErasure erasure) {
        return new TenantDataErasureResponse(erasure.tenantId().value(), erasure.requestedBy(),
                erasure.executedAt(), erasure.usersAnonymized(), erasure.couriersAnonymized(), erasure.devicesRetired());
    }

    public static TenantDataExportResponse toResponse(final TenantDataExport export) {
        return new TenantDataExportResponse(
                TenantDataExportResponse.FORMAT,
                export.exportedAt(),
                export.exportedBy(),
                toTenant(export.tenant()),
                export.users().stream().map(TenantDirectoryResponseMapper::toResponse).toList(),
                export.departments().stream().map(TenantDirectoryResponseMapper::toResponse).toList(),
                export.couriers().stream().map(TenantDirectoryResponseMapper::toResponse).toList(),
                export.devices().stream().map(TenantOperationsResponseMapper::toResponse).toList(),
                export.apiKeys().stream().map(TenantOperationsResponseMapper::toResponse).toList(),
                export.shipmentSettings().values(),
                export.auditLog().stream().map(PlatformAdministrationResponseMapper::toResponse).toList());
    }

    private static TenantDataExportResponse.Tenant toTenant(final TenantProfile profile) {
        return new TenantDataExportResponse.Tenant(profile.tenantId().value(), profile.companyName(),
                profile.taxId(), profile.contactEmail(), profile.contactPhone(), profile.contractStartDate(),
                profile.contractEndDate(), profile.foundedDate(), profile.status(), profile.createdAt());
    }
}
