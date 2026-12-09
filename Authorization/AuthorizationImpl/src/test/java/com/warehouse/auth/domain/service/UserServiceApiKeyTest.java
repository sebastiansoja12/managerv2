package com.warehouse.auth.domain.service;

import com.warehouse.auth.domain.port.secondary.UserEventPublisher;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.port.secondary.DepartmentServicePort;
import com.warehouse.auth.domain.port.secondary.UserRepository;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceApiKeyTest {

    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserServiceImpl(userRepository, mock(DepartmentServicePort.class),
                mock(RolePermissionService.class), mock(UserEventPublisher.class));
    }

    @Test
    void shouldChangeApiKeyOnUser() {
        final UserId userId = new UserId(10L);
        final OrganizationUser user = OrganizationUser.of(userId, "s-soja", "password", "Sebastian", "Soja",
                "sebastian5152@wp.pl", OrganizationUser.Role.USER, new DepartmentId(10L), "old-api-key");
        when(userRepository.findById(userId)).thenReturn(user);

        userService.changeApiKey(userId, "new-api-key");

        assertThat(user.getApiKey()).isEqualTo("new-api-key");
        verify(userRepository).createOrUpdate(user);
    }
}
