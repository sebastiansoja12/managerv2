package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.primary.TenantAdminActionPort;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.DepartmentAssignmentRunResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantJobRunResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.TenantAdminActionResponseMapper;
import jakarta.validation.constraints.Positive;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@Validated
@RestController
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class TenantAdminActionController {

    private final TenantAdminActionPort tenantAdminActionPort;

    public TenantAdminActionController(final TenantAdminActionPort tenantAdminActionPort) {
        this.tenantAdminActionPort = tenantAdminActionPort;
    }

    @GetMapping("/platform/tenant-jobs")
    public ResponseEntity<List<String>> findJobTypes() {
        return ResponseEntity.ok(tenantAdminActionPort.jobTypes().stream().map(TenantJobType::name).toList());
    }

    @PostMapping("/tenants/{tenantId}/admin-actions/jobs/{jobType}")
    public ResponseEntity<TenantJobRunResponse> runJob(@PathVariable @Positive final Long tenantId,
                                                         @PathVariable final TenantJobType jobType) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(TenantAdminActionResponseMapper.toResponse(
                        tenantAdminActionPort.runJob(TenantId.of(tenantId), jobType)));
    }

    @GetMapping("/tenants/{tenantId}/admin-actions/courier-assignment-runs")
    public ResponseEntity<List<DepartmentAssignmentRunResponse>> findCourierAssignmentRuns(
            @PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(tenantAdminActionPort.findCourierAssignmentRuns(TenantId.of(tenantId)).stream()
                        .map(TenantAdminActionResponseMapper::toResponse)
                        .toList());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalState(final IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<String> handleBadRequest(final RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }
}
