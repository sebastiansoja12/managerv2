package com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.application.port.primary.TenantSubscriptionPort;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.api.AssignSubscriptionApiRequest;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.api.TenantSubscriptionApiResponse;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.mapper.TenantSubscriptionApiMapper;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tenants/{tenantId}/subscription")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class TenantSubscriptionController {

    private final TenantSubscriptionPort tenantSubscriptionPort;

    public TenantSubscriptionController(final TenantSubscriptionPort tenantSubscriptionPort) {
        this.tenantSubscriptionPort = tenantSubscriptionPort;
    }

    @GetMapping
    public ResponseEntity<TenantSubscriptionApiResponse> find(@PathVariable final TenantId tenantId) {
        return tenantSubscriptionPort.find(tenantId)
                .map(TenantSubscriptionApiMapper::toResponse)
                .map(response -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(response))
                .orElseGet(() -> ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build());
    }

    @PutMapping
    public ResponseEntity<TenantSubscriptionApiResponse> assign(@PathVariable final TenantId tenantId,
                                                                  @Valid @RequestBody final AssignSubscriptionApiRequest request) {
        return ResponseEntity.ok(TenantSubscriptionApiMapper.toResponse(tenantSubscriptionPort.assign(
                TenantSubscriptionApiMapper.toCommand(tenantId, request))));
    }
}
