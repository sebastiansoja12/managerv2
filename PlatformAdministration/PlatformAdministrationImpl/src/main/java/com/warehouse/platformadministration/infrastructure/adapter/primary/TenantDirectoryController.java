package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.primary.TenantDirectoryPort;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.CreateTenantCourierRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.CreateTenantDepartmentRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.CreateTenantUserRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantCourierResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantDepartmentResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantUserResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.ValueResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.TenantDirectoryRequestMapper;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.TenantDirectoryResponseMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/tenants/{tenantId}")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class TenantDirectoryController {

    private final TenantDirectoryPort tenantDirectoryPort;

    public TenantDirectoryController(final TenantDirectoryPort tenantDirectoryPort) {
        this.tenantDirectoryPort = tenantDirectoryPort;
    }

    @GetMapping("/users")
    public ResponseEntity<List<TenantUserResponse>> findUsers(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok(tenantDirectoryPort.findUsers(TenantId.of(tenantId))
                .stream()
                .map(TenantDirectoryResponseMapper::toResponse)
                .toList());
    }

    @PostMapping("/users")
    public ResponseEntity<ValueResponse<Long>> createUser(@PathVariable @Positive final Long tenantId,
                                                          @Valid @RequestBody final CreateTenantUserRequest request) {
        final UserId userId = tenantDirectoryPort.createUser(TenantId.of(tenantId),
                TenantDirectoryRequestMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(new ValueResponse<>(userId.value()));
    }

    @GetMapping("/departments")
    public ResponseEntity<List<TenantDepartmentResponse>> findDepartments(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok(tenantDirectoryPort.findDepartments(TenantId.of(tenantId))
                .stream()
                .map(TenantDirectoryResponseMapper::toResponse)
                .toList());
    }

    @PostMapping("/departments")
    public ResponseEntity<ValueResponse<String>> createDepartment(
            @PathVariable @Positive final Long tenantId,
            @Valid @RequestBody final CreateTenantDepartmentRequest request) {
        final DepartmentCode departmentCode = tenantDirectoryPort.createDepartment(TenantId.of(tenantId),
                TenantDirectoryRequestMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(new ValueResponse<>(departmentCode.getValue()));
    }

    @GetMapping("/couriers")
    public ResponseEntity<List<TenantCourierResponse>> findCouriers(@PathVariable @Positive final Long tenantId) {
        return ResponseEntity.ok(tenantDirectoryPort.findCouriers(TenantId.of(tenantId))
                .stream()
                .map(TenantDirectoryResponseMapper::toResponse)
                .toList());
    }

    @PostMapping("/couriers")
    public ResponseEntity<ValueResponse<String>> createCourier(
            @PathVariable @Positive final Long tenantId,
            @Valid @RequestBody final CreateTenantCourierRequest request) {
        final SupplierCode supplierCode = tenantDirectoryPort.createCourier(TenantId.of(tenantId),
                TenantDirectoryRequestMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(new ValueResponse<>(supplierCode.value()));
    }
}
