package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.primary.TenantSettingsPort;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.ChangeTenantPaymentsRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Validated
@RestController
@RequestMapping("/tenants/{tenantId}/settings")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class TenantSettingsController {

    private final TenantSettingsPort tenantSettingsPort;

    public TenantSettingsController(final TenantSettingsPort tenantSettingsPort) {
        this.tenantSettingsPort = tenantSettingsPort;
    }

    @GetMapping("/shipment")
    public ResponseEntity<Map<String, Object>> findShipmentSettings(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(tenantSettingsPort.findShipmentSettings(TenantId.of(tenantId)).values());
    }

    @PutMapping("/shipment")
    public ResponseEntity<Map<String, Object>> updateShipmentSettings(@PathVariable @Positive final Long tenantId,
                                                                      @RequestBody final Map<String, Object> request) {
        return ResponseEntity.ok(tenantSettingsPort.updateShipmentSettings(TenantId.of(tenantId),
                new TenantShipmentSettings(request)).values());
    }

    @PutMapping("/payments")
    public ResponseEntity<Map<String, Object>> changePayments(@PathVariable @Positive final Long tenantId,
                                                              @Valid @RequestBody
                                                              final ChangeTenantPaymentsRequest request) {
        return ResponseEntity.ok(tenantSettingsPort.changePayments(TenantId.of(tenantId),
                request.paymentsEnabled()).values());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalState(final IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }
}
