package com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.organisationstructure.subscription.application.port.primary.TenantSubscriptionPort;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.api.CurrentSubscriptionApiResponse;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.mapper.TenantSubscriptionApiMapper;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subscription")
@AccessUserControl
public class CurrentSubscriptionController {

    private final TenantSubscriptionPort tenantSubscriptionPort;

    public CurrentSubscriptionController(final TenantSubscriptionPort tenantSubscriptionPort) {
        this.tenantSubscriptionPort = tenantSubscriptionPort;
    }

    @GetMapping
    public ResponseEntity<CurrentSubscriptionApiResponse> current() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(TenantSubscriptionApiMapper.toCurrentResponse(tenantSubscriptionPort.findCurrent(),
                        tenantSubscriptionPort.isCurrentAccessAllowed()));
    }
}
