package com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.dto.CreateTenantApiRequest;
import com.warehouse.organisationstructure.api.dto.TenantDto;
import com.warehouse.organisationstructure.api.dto.UpdateTenantApiRequest;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPort;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary.mapper.TenantRequestMapper;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary.mapper.TenantResponseMapper;

import java.util.List;

@RestController
@RequestMapping("/tenants")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class TenantController {

    private final TenantPort tenantPort;

    public TenantController(final TenantPort tenantPort) {
        this.tenantPort = tenantPort;
    }

    @GetMapping
    public ResponseEntity<List<TenantDto>> getAll() {
        return ResponseEntity.ok(tenantPort.getAll()
                .stream()
                .map(TenantResponseMapper::toDto)
                .toList());
    }

    @GetMapping("/{tenantId}")
    public ResponseEntity<TenantDto> getById(@PathVariable final Long tenantId) {
        return ResponseEntity.ok(TenantResponseMapper.toDto(tenantPort.getById(TenantId.of(tenantId))));
    }

    @PostMapping
    public ResponseEntity<TenantIdDto> create(@RequestBody final CreateTenantApiRequest request) {
        final CreateTenantCommand command = TenantRequestMapper.toCommand(request);
        final TenantId tenantId = tenantPort.create(command);
        return ResponseEntity.ok(TenantResponseMapper.toDtoId(tenantId));
    }

    @PutMapping("/{tenantId}")
    public ResponseEntity<TenantDto> update(@PathVariable final Long tenantId,
                                              @RequestBody final UpdateTenantApiRequest request) {
        final UpdateTenantCommand command = TenantRequestMapper.toCommand(request);
        return ResponseEntity.ok(TenantResponseMapper.toDto(tenantPort.update(TenantId.of(tenantId), command)));
    }
}
