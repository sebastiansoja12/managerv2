package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.mapper;

import com.warehouse.auth.event.TenantCreatedEvent;
import com.warehouse.auth.infrastructure.dto.DepartmentCodeDto;
import com.warehouse.auth.infrastructure.dto.TenantIdDto;
import com.warehouse.auth.infrastructure.dto.RegisteringUserDto;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantProvisioningDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

import java.util.function.Consumer;

public final class TenantUserNotifyMapper {

    private TenantUserNotifyMapper() {
    }

    public static TenantCreatedEvent toEvent(final TenantSnapshot snapshot) {
        return toEvent(snapshot, userId -> {
        }, userId -> {
        });
    }

    public static TenantCreatedEvent toEvent(final TenantSnapshot snapshot,
                                               final Consumer<UserId> userCreatedId) {
        return toEvent(snapshot, userId -> {
        }, userCreatedId);
    }

    public static TenantCreatedEvent toEvent(final TenantSnapshot snapshot,
                                               final Consumer<UserId> beforeUserCreated,
                                               final Consumer<UserId> userCreatedId) {
        final TenantProvisioningDetails provisioningDetails = snapshot.provisioningDetails();
        return new TenantCreatedEvent(new RegisteringUserDto(
                provisioningDetails.userFirstName(),
                provisioningDetails.userLastName(),
                provisioningDetails.username(),
                provisioningDetails.password(),
                provisioningDetails.language(),
                provisioningDetails.email(),
                new DepartmentCodeDto(provisioningDetails.firstDepartment().departmentCode()),
                new TenantIdDto(snapshot.tenantId().getValue())
        ), beforeUserCreated, userCreatedId);
    }
}
