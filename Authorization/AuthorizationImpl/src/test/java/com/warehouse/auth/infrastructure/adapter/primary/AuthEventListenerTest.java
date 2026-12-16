package com.warehouse.auth.infrastructure.adapter.primary;

import com.warehouse.auth.domain.model.RolePermission;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.application.port.primary.AuthenticationPort;
import com.warehouse.auth.application.service.ApiKeyEncoder;
import com.warehouse.auth.application.service.DepartmentService;
import com.warehouse.auth.application.service.JwtService;
import com.warehouse.auth.application.service.RolePermissionService;
import com.warehouse.auth.domain.vo.RolePermissionId;
import com.warehouse.auth.event.OperatorCreatedEvent;
import com.warehouse.auth.infrastructure.dto.DepartmentCodeDto;
import com.warehouse.auth.infrastructure.dto.OperatorIdDto;
import com.warehouse.auth.infrastructure.dto.RegisteringUserDto;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.application.service.UserRegistrationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthEventListenerTest {

    private final AuthenticationPort authenticationPort = mock(AuthenticationPort.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final DepartmentServicePort departmentServicePort = mock(DepartmentServicePort.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final DepartmentService departmentService = mock(DepartmentService.class);

    private AuthEventListener listener;

    @BeforeEach
    void setUp() {
        final RolePermissionService rolePermissionService = mock(RolePermissionService.class);
        when(rolePermissionService.findForRole(OrganizationUser.Role.SUPERADMIN)).thenReturn(Set.of(
                new RolePermission(new RolePermissionId(1L), UserPermission.ROLE_ADMIN_UPDATE)
        ));

        final ApiKeyEncoder apiKeyEncoder = new ApiKeyEncoder() {
            @Override
            public com.warehouse.auth.domain.vo.ApiKey encode(final OrganizationUser user) {
                return new com.warehouse.auth.domain.vo.ApiKey(user.getUserId(), "encoded-api-key");
            }

            @Override
            public com.warehouse.auth.domain.vo.ApiKey encode(final UserId userId, final String username) {
                return new com.warehouse.auth.domain.vo.ApiKey(userId, "encoded-api-key");
            }

            @Override
            public com.warehouse.auth.domain.vo.ApiKey decode(final com.warehouse.auth.domain.vo.ApiKey apiKey) {
                return new com.warehouse.auth.domain.vo.ApiKey(apiKey.userId(), "encoded-api-key");
            }
        };
        listener = new AuthEventListener(authenticationPort,
                new UserRegistrationService(userRepository, departmentServicePort, mock(UserEventPublisher.class)), jwtService, passwordEncoder,
                apiKeyEncoder, departmentService, rolePermissionService);
    }

    @Test
    void shouldCreateInitialAdminUserAfterOperatorCreatedEvent() {
        final AtomicBoolean resourcesProvisioned = new AtomicBoolean();
        final AtomicReference<UserId> reservedUserId = new AtomicReference<>();
        final AtomicReference<UserId> publishedUserId = new AtomicReference<>();
        final RegisteringUserDto registeringUser = new RegisteringUserDto(
                "Sebastian",
                "Soja",
                "s-soja",
                "raw-password",
                "PL",
                "sebastian@test.pl",
                new DepartmentCodeDto("TST"),
                new OperatorIdDto(500L)
        );
        final OperatorCreatedEvent event = new OperatorCreatedEvent(
                registeringUser,
                userId -> {
                    reservedUserId.set(userId);
                    resourcesProvisioned.set(true);
                },
                publishedUserId::set
        );

        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(departmentService.getDepartmentId(new DepartmentCode("TST"))).thenAnswer(invocation -> {
            assertThat(resourcesProvisioned.get()).isTrue();
            return new DepartmentId(91L);
        });

        listener.handle(event);

        final ArgumentCaptor<OrganizationUser> userCaptor = ArgumentCaptor.forClass(OrganizationUser.class);
        verify(userRepository).createOrUpdate(userCaptor.capture());
        final OrganizationUser createdUser = userCaptor.getValue();
        assertThat(createdUser.getUserId()).isNotNull();
        assertThat(createdUser.operatorId()).isEqualTo(OperatorId.of(500L));
        assertThat(createdUser.getRole()).isEqualTo(OrganizationUser.Role.SUPERADMIN);
        assertThat(createdUser.isInitial()).isTrue();
        assertThat(createdUser.getPassword()).isEqualTo("encoded-password");
        assertThat(createdUser.getApiKey()).isEqualTo("encoded-api-key");
        assertThat(createdUser.getDepartmentId()).isEqualTo(new DepartmentId(91L));
        assertThat(reservedUserId.get()).isEqualTo(createdUser.getUserId());
        assertThat(publishedUserId.get()).isEqualTo(createdUser.getUserId());
    }
}
