package com.warehouse.auditlog.infrastructure.adapter.secondary;

import com.warehouse.auditlog.application.port.secondary.AuditLogActorServicePort;
import com.warehouse.auditlog.domain.vo.AuditLogActor;
import com.warehouse.auth.UserApiService;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;

import java.util.Optional;

public class AuditLogActorServiceAdapter implements AuditLogActorServicePort {

    private final TenantContextProvider operatorContextProvider;

    private final UserApiService userApiService;

    public AuditLogActorServiceAdapter(final TenantContextProvider operatorContextProvider,
                                       final UserApiService userApiService) {
        this.operatorContextProvider = operatorContextProvider;
        this.userApiService = userApiService;
    }

    @Override
    public Optional<AuditLogActor> currentActor() {
        return this.operatorContextProvider.currentContext()
                .filter(context -> context.operatorId() != null)
                .map(this::toActor);
    }

    private AuditLogActor toActor(final TenantDetails context) {
        final UserId userId = context.userId();
        return new AuditLogActor(context.operatorId(), context.departmentId(), userId,
                userId == null ? null : new Username(this.userApiService.findById(userId).username()));
    }
}
