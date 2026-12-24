package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.platformadministration.domain.vo.TenantApiKey;
import com.warehouse.auth.UserApiService;
import com.warehouse.auth.infrastructure.dto.UserIdDto;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantUser;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper.TenantDirectoryServiceMapper;

import java.util.List;

public class TenantUserServiceAdapter implements TenantUserServicePort {

    private final UserApiService userApiService;

    private final TenantScopeExecutor tenantScopeExecutor;

    public TenantUserServiceAdapter(final UserApiService userApiService,
                                      final TenantScopeExecutor tenantScopeExecutor) {
        this.userApiService = userApiService;
        this.tenantScopeExecutor = tenantScopeExecutor;
    }

    @Override
    public List<TenantUser> findAll(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, () -> userApiService.findAll()
                .stream()
                .map(TenantDirectoryServiceMapper::toTenantUser)
                .toList());
    }

    @Override
    public UserId create(final TenantScope tenantScope, final CreateTenantUserCommand command) {
        final UserIdDto userId = tenantScopeExecutor.execute(tenantScope,
                () -> userApiService.createTenantUser(tenantScope.tenantId(),
                        TenantDirectoryServiceMapper.toCreateTenantUserApiRequest(command)));
        return new UserId(userId.value());
    }

    @Override
    public List<TenantApiKey> findApiKeys(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, () -> userApiService.findApiKeys()
                .stream()
                .map(apiKey -> new TenantApiKey(new UserId(apiKey.userId().value()), apiKey.username(),
                        apiKey.firstName(), apiKey.lastName(), apiKey.role(),
                        apiKey.departmentCode() != null ? new DepartmentCode(apiKey.departmentCode()) : null))
                .toList());
    }

    @Override
    public void revokeApiKey(final TenantScope tenantScope, final UserId userId) {
        tenantScopeExecutor.execute(tenantScope, () -> {
            userApiService.revokeApiKey(userId);
            return null;
        });
    }

    @Override
    public int anonymizeAll(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, userApiService::anonymizeTenantUsers);
    }
}
