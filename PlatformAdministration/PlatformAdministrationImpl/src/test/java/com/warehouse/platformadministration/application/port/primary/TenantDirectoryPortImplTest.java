package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantDepartmentCommand;
import com.warehouse.platformadministration.application.port.secondary.TenantCourierServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDepartmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantUser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TenantDirectoryPortImplTest {

    private final TenantServicePort tenantServicePort = mock(TenantServicePort.class);

    private final TenantUserServicePort tenantUserServicePort = mock(TenantUserServicePort.class);

    private final TenantDepartmentServicePort tenantDepartmentServicePort = mock(TenantDepartmentServicePort.class);

    private final TenantCourierServicePort tenantCourierServicePort = mock(TenantCourierServicePort.class);

    private final TenantDirectoryPort tenantDirectoryPort = new TenantDirectoryPortImpl(tenantServicePort,
            tenantUserServicePort, tenantDepartmentServicePort, tenantCourierServicePort);

    @Test
    void shouldReturnUsersOfSelectedTenant() {
        final TenantId tenantId = TenantId.of(10L);
        final TenantScope tenantScope = new TenantScope(tenantId, new UserId(1L));
        final TenantUser user = new TenantUser(new UserId(2L), "user", "First", "Last", "user@test.pl",
                "USER", new DepartmentCode("KT1"), false);
        when(tenantServicePort.findScope(tenantId)).thenReturn(Optional.of(tenantScope));
        when(tenantUserServicePort.findAll(tenantScope)).thenReturn(List.of(user));

        final List<TenantUser> users = tenantDirectoryPort.findUsers(tenantId);

        assertThat(users).containsExactly(user);
    }

    @Test
    void shouldThrowExceptionWhenTenantDoesNotExist() {
        final TenantId tenantId = TenantId.of(99L);
        when(tenantServicePort.findScope(tenantId)).thenReturn(Optional.empty());
        final CreateTenantDepartmentCommand command = new CreateTenantDepartmentCommand(new DepartmentCode("KT2"),
                "Katowice", "Testowa 1", "40-001", "PL", "1234567890", "+48123456789", "08:00-16:00",
                "kt2@test.pl", "BRANCH");

        assertThrows(TenantNotFoundException.class, () -> tenantDirectoryPort.createDepartment(tenantId, command));

        verifyNoInteractions(tenantDepartmentServicePort);
    }
}
