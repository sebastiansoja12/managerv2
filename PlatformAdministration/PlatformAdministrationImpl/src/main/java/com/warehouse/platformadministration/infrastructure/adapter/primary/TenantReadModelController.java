package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.primary.ReadModelRebuildPort;
import com.warehouse.platformadministration.application.port.primary.command.StartReadModelRebuildCommand;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.ReadModelRebuildJobResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.StartReadModelRebuildRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.PlatformSystemResponseMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Validated
@RestController
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class TenantReadModelController {

    private final ReadModelRebuildPort readModelRebuildPort;

    public TenantReadModelController(final ReadModelRebuildPort readModelRebuildPort) {
        this.readModelRebuildPort = readModelRebuildPort;
    }

    @GetMapping("/platform/read-models/types")
    public ResponseEntity<List<String>> findReadModelTypes() {
        return ResponseEntity.ok(readModelRebuildPort.readModelTypes());
    }

    @GetMapping("/platform/read-models/jobs/{jobId}")
    public ResponseEntity<ReadModelRebuildJobResponse> findJob(@PathVariable final UUID jobId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PlatformSystemResponseMapper.toResponse(readModelRebuildPort.find(jobId)));
    }

    @GetMapping("/tenants/{tenantId}/read-models/jobs")
    public ResponseEntity<List<ReadModelRebuildJobResponse>> findLatestJobs(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(readModelRebuildPort.findLatest(TenantId.of(tenantId))
                        .stream()
                        .map(PlatformSystemResponseMapper::toResponse)
                        .toList());
    }

    @PostMapping("/tenants/{tenantId}/read-models/{readModelType}/rebuild")
    public ResponseEntity<ReadModelRebuildJobResponse> rebuild(@PathVariable @Positive final Long tenantId,
                                                               @PathVariable final String readModelType,
                                                               @Valid @RequestBody final StartReadModelRebuildRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(PlatformSystemResponseMapper.toResponse(readModelRebuildPort.start(TenantId.of(tenantId),
                        new StartReadModelRebuildCommand(readModelType, request.dateFrom(), request.dateTo()))));
    }
}
