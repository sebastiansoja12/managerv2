package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.warehouse.auth.UserApiService;
import com.warehouse.auth.infrastructure.dto.TenantIdDto;
import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.auth.infrastructure.dto.UserIdDto;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.domain.vo.User;
import com.warehouse.terminal.infrastructure.adapter.secondary.UserServiceAdapter;

class UserServiceAdapterTest {

    private final UserApiService userApiService = mock(UserApiService.class);

    private final UserServiceAdapter userServiceAdapter = new UserServiceAdapter(userApiService);

    @Test
    void shouldMapKnownUser() {
        when(userApiService.findById(DeviceAccessFixture.OWNER_ID))
                .thenReturn(userDto(new TenantIdDto(DeviceAccessFixture.TENANT_ID.value())));

        final User user = userServiceAdapter.findUserById(DeviceAccessFixture.OWNER_ID);

        assertEquals(new User(DeviceAccessFixture.OWNER_ID, DeviceAccessFixture.DEPARTMENT_CODE,
                new Username("jkowalski"), DeviceAccessFixture.TENANT_ID), user);
    }

    @Test
    void shouldMapUserWithoutTenant() {
        when(userApiService.findByUsername("jkowalski")).thenReturn(userDto(null));

        final User user = userServiceAdapter.findUserByUsername("jkowalski");

        assertEquals(DeviceAccessFixture.OWNER_ID, user.userId());
        assertNull(user.tenantId());
    }

    @Test
    void shouldReturnNoUserWhenUserIsMissing() {
        assertNull(userServiceAdapter.findUserById(DeviceAccessFixture.OTHER_USER_ID));
    }

    private UserDto userDto(final TenantIdDto tenantId) {
        return new UserDto(new UserIdDto(DeviceAccessFixture.OWNER_ID.value()), "jkowalski", null, null, null, null,
                DeviceAccessFixture.DEPARTMENT_CODE.value(), null, null, null, tenantId, null, null);
    }
}
