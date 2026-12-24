package com.warehouse.commonassets.context;

import java.util.Collections;
import java.util.function.Supplier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;

@Component
public class TenantContext {

    public <T> T runAs(final TenantId tenantId, final Supplier<T> operation) {
        return runWithPrincipal(tenantId, tenantId, null, operation);
    }

    public <T> T runAs(final TenantId tenantId, final UserId userId, final Supplier<T> operation) {
        return runWithPrincipal(tenantId, userId, null, operation);
    }

    public <T> T runAs(final TenantId tenantId,
                       final UserId userId,
                       final DepartmentId departmentId,
                       final Supplier<T> operation) {
        return runWithPrincipal(tenantId, userId, departmentId, operation);
    }

    private <T> T runWithPrincipal(final TenantId tenantId,
                                   final Object principal,
                                   final DepartmentId departmentId,
                                   final Supplier<T> operation) {
        final Authentication previousAuthentication = SecurityContextHolder.getContext().getAuthentication();
        login(principal, tenantId, departmentId);
        try {
            return operation.get();
        } finally {
            logout(previousAuthentication);
        }
    }

    public void runAs(final TenantId tenantId, final Runnable operation) {
        runAs(tenantId, () -> {
            operation.run();
            return null;
        });
    }

    public void runAs(final TenantId tenantId, final UserId userId, final Runnable operation) {
        runAs(tenantId, userId, () -> {
            operation.run();
            return null;
        });
    }

    public void runAs(final TenantId tenantId,
                      final UserId userId,
                      final DepartmentId departmentId,
                      final Runnable operation) {
        runAs(tenantId, userId, departmentId, () -> {
            operation.run();
            return null;
        });
    }

    public void assignTenant(final TenantId tenantId) {
        assignTenantContext(tenantId, null, null);
    }

    public void assignTenantContext(final TenantId tenantId,
                                      final UserId userId,
                                      final DepartmentId departmentId) {
        login(userId == null ? tenantId : userId, tenantId, departmentId);
    }

    public void clear() {
        SecurityContextHolder.clearContext();
    }

    private void login(final Object principal,
                       final TenantId tenantId,
                       final DepartmentId departmentId) {
        final SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernameTenantPasswordAuthenticationToken(
                principal,
                tenantId,
                departmentId,
                null,
                Collections.emptyList()
        ));
        SecurityContextHolder.setContext(context);
    }

    private void logout(final Authentication previousAuthentication) {
        if (previousAuthentication == null) {
            SecurityContextHolder.clearContext();
        } else {
            final SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(previousAuthentication);
            SecurityContextHolder.setContext(context);
        }
    }
}
