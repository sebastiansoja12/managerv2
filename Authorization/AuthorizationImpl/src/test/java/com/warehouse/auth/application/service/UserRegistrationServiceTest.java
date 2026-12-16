package com.warehouse.auth.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.warehouse.auth.application.port.primary.result.RegisterResponse;
import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.domain.event.UserCreatedEvent;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;

class UserRegistrationServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);

    private final DepartmentServicePort departmentServicePort = mock(DepartmentServicePort.class);

    private final UserEventPublisher userEventPublisher = mock(UserEventPublisher.class);

    private final UserRegistrationService userRegistrationService = new UserRegistrationService(userRepository,
            departmentServicePort, userEventPublisher);

    @Test
    void shouldSaveUserPublishEventAndReturnResponse() {
        final OrganizationUser user = OrganizationUser.of(new UserId(10L), "s-soja", "test", "Sebastian", "Soja",
                "s-soja@test.pl", OrganizationUser.Role.USER, new DepartmentId(10L), "");
        when(departmentServicePort.getDepartmentCode(new DepartmentId(10L))).thenReturn(new DepartmentCode("TST"));

        final RegisterResponse response = userRegistrationService.register(user);

        assertThat(response.userResponse().username()).isEqualTo("s-soja");
        verify(userRepository).createOrUpdate(user);
        verify(userEventPublisher).publish(any(UserCreatedEvent.class));
    }

    @Test
    void shouldGenerateSixDigitUserId() {
        assertThat(userRegistrationService.nextUserId().value()).isBetween(100000L, 999999L);
    }
}
