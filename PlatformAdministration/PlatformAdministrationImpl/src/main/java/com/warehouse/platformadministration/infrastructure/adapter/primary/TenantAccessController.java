package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.primary.TenantAccessPort;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantAccessResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.PlatformSystemResponseMapper;
import jakarta.validation.constraints.Positive;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/tenants/{tenantId}/access")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class TenantAccessController {

    private final TenantAccessPort tenantAccessPort;

    public TenantAccessController(final TenantAccessPort tenantAccessPort) {
        this.tenantAccessPort = tenantAccessPort;
    }

    @GetMapping
    public ResponseEntity<TenantAccessResponse> findAccess(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PlatformSystemResponseMapper.toResponse(tenantAccessPort.findAccess(TenantId.of(tenantId))));
    }

    @PostMapping("/sessions/revoke")
    public ResponseEntity<Void> revokeSessions(@PathVariable @Positive final Long tenantId) {
        tenantAccessPort.revokeSessions(TenantId.of(tenantId));
        return ResponseEntity.noContent().build();
    }
}
