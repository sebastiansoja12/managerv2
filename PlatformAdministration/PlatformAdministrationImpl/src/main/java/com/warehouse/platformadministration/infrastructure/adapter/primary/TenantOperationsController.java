package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.primary.TenantDataPort;
import com.warehouse.platformadministration.application.port.primary.TenantDevicePort;
import com.warehouse.platformadministration.application.port.primary.TenantOnboardingPort;
import com.warehouse.platformadministration.application.port.primary.command.EraseTenantDataCommand;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.ChangeDeviceStatusRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.EraseTenantDataRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantApiKeyResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantDataErasureResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantDataExportResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantDeviceResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantOnboardingResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.TenantOperationsResponseMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Validated
@RestController
@RequestMapping("/tenants/{tenantId}")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class TenantOperationsController {

    private final TenantOnboardingPort tenantOnboardingPort;

    private final TenantDevicePort tenantDevicePort;

    private final TenantDataPort tenantDataPort;

    public TenantOperationsController(final TenantOnboardingPort tenantOnboardingPort,
                                        final TenantDevicePort tenantDevicePort,
                                        final TenantDataPort tenantDataPort) {
        this.tenantOnboardingPort = tenantOnboardingPort;
        this.tenantDevicePort = tenantDevicePort;
        this.tenantDataPort = tenantDataPort;
    }

    @GetMapping("/onboarding")
    public ResponseEntity<TenantOnboardingResponse> onboarding(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(TenantOperationsResponseMapper.toResponse(tenantOnboardingPort.find(TenantId.of(tenantId))));
    }

    @GetMapping("/devices")
    public ResponseEntity<List<TenantDeviceResponse>> devices(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(tenantDevicePort.findDevices(TenantId.of(tenantId))
                        .stream()
                        .map(TenantOperationsResponseMapper::toResponse)
                        .toList());
    }

    @PostMapping("/devices/{deviceId}/revoke")
    public ResponseEntity<Void> revokeDevice(@PathVariable @Positive final Long tenantId,
                                             @PathVariable final String deviceId) {
        tenantDevicePort.revokeDevice(TenantId.of(tenantId), deviceId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/devices/{deviceId}/status")
    public ResponseEntity<Void> changeDeviceStatus(@PathVariable @Positive final Long tenantId,
                                                   @PathVariable final String deviceId,
                                                   @Valid @RequestBody final ChangeDeviceStatusRequest request) {
        tenantDevicePort.changeDeviceStatus(TenantId.of(tenantId), deviceId, request.status());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api-keys")
    public ResponseEntity<List<TenantApiKeyResponse>> apiKeys(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(tenantDevicePort.findApiKeys(TenantId.of(tenantId))
                        .stream()
                        .map(TenantOperationsResponseMapper::toResponse)
                        .toList());
    }

    @DeleteMapping("/api-keys/{userId}")
    public ResponseEntity<Void> revokeApiKey(@PathVariable @Positive final Long tenantId,
                                             @PathVariable @Positive final Long userId) {
        tenantDevicePort.revokeApiKey(TenantId.of(tenantId), new UserId(userId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/data-export")
    public ResponseEntity<TenantDataExportResponse> export(@PathVariable @Positive final Long tenantId) {
        final String fileName = "tenant-" + tenantId + "-export-" + LocalDate.now(ZoneOffset.UTC) + ".json";
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                .body(TenantOperationsResponseMapper.toResponse(tenantDataPort.export(TenantId.of(tenantId))));
    }

    @GetMapping("/data-erasure")
    public ResponseEntity<TenantDataErasureResponse> lastErasure(@PathVariable @Positive final Long tenantId) {
        return tenantDataPort.findLastErasure(TenantId.of(tenantId))
                .map(erasure -> ResponseEntity.ok()
                        .cacheControl(CacheControl.noStore())
                        .body(TenantOperationsResponseMapper.toResponse(erasure)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/data-erasure")
    public ResponseEntity<TenantDataErasureResponse> erase(@PathVariable @Positive final Long tenantId,
                                                             @Valid @RequestBody final EraseTenantDataRequest request) {
        return ResponseEntity.ok(TenantOperationsResponseMapper.toResponse(tenantDataPort.erase(
                TenantId.of(tenantId), new EraseTenantDataCommand(request.confirmation()))));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalState(final IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }
}
