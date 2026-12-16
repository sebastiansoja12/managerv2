package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.configuration.ApiKeyProvider;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import java.util.List;
import java.util.Optional;
import com.warehouse.auth.application.service.ApiEncoderImpl;
import com.warehouse.auth.application.service.ApiKeyEncoder;
import com.warehouse.auth.application.service.AuthenticationService;
import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.auth.application.port.secondary.RolePermissionRepository;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.application.service.RolePermissionServiceImpl;
import com.warehouse.commonassets.identificator.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserPortImplTest {

    private final ApiKeyEncoder apiKeyEncoder = apiKeyEncoder();

    private final UserRepository userRepository = mock(UserRepository.class);

    private final AuthenticationService authenticationService = mock(AuthenticationService.class);

    private final UserPort userPort = new UserPortImpl(userRepository, mock(DepartmentServicePort.class),
            new RolePermissionServiceImpl(mock(RolePermissionRepository.class)), mock(UserEventPublisher.class),
            authenticationService, apiKeyEncoder);

    @Test
    void shouldStoreAuthenticationHashAndPassSecretForEncryptedStorage() {
        final UserId userId = new UserId(17L);
        final OrganizationUser user = user(userId);
        when(userRepository.findById(userId)).thenReturn(user);

        final String generatedApiKey = userPort.regenerateApiKey(userId);

        verify(userRepository).saveApiKey(user, generatedApiKey);
        assertThat(user.getApiKey()).isNotEqualTo(generatedApiKey);
        assertThat(user.getApiKey()).isEqualTo(apiKeyEncoder.encode(userId, generatedApiKey).key());
    }

    @Test
    void shouldGenerateDifferentApiKeysForSameUser() {
        final UserId userId = new UserId(17L);
        when(userRepository.findById(userId)).thenReturn(user(userId));

        assertThat(userPort.regenerateApiKey(userId)).isNotEqualTo(userPort.regenerateApiKey(userId));
    }

    @Test
    void shouldDeleteApiKeyOfUser() {
        final UserId userId = new UserId(17L);
        final OrganizationUser user = user(userId);
        user.changeApiKey("old-api-key");
        when(userRepository.findById(userId)).thenReturn(user);

        userPort.deleteApiKey(userId);

        assertThat(user.getApiKey()).isNull();
        verify(userRepository).createOrUpdate(user);
    }

    @Test
    void shouldRevealOnlyOwnActiveApiKey() {
        final UserId userId = new UserId(17L);
        final OrganizationUser user = user(userId);
        user.issueApiKey("stored-hash", Instant.now());
        when(authenticationService.currentUserId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(user);
        when(userRepository.findApiKeySecret(userId)).thenReturn(Optional.of("raw-secret"));

        assertThat(userPort.revealApiKey(userId)).isEqualTo("raw-secret");
        assertThatThrownBy(() -> userPort.revealApiKey(new UserId(99L))).isInstanceOf(ProblemDetailsException.class)
                .satisfies(exception -> assertThat(((ProblemDetailsException) exception).getStatus()).isEqualTo(403));

        when(userRepository.findApiKeySecret(userId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userPort.revealApiKey(userId)).isInstanceOf(ProblemDetailsException.class)
                .satisfies(exception -> assertThat(((ProblemDetailsException) exception).getStatus()).isEqualTo(409));

        user.changeApiKey(null);
        assertThatThrownBy(() -> userPort.revealApiKey(userId)).isInstanceOf(ProblemDetailsException.class)
                .satisfies(exception -> assertThat(((ProblemDetailsException) exception).getStatus()).isEqualTo(404));
    }

    @Test
    void shouldAnonymizeAllUsers() {
        final OrganizationUser first = user(new UserId(1L));
        final OrganizationUser second = user(new UserId(2L));
        when(userRepository.findAll()).thenReturn(List.of(first, second));

        assertThat(userPort.anonymizeAll()).isEqualTo(2);

        verify(userRepository).createOrUpdate(first);
        verify(userRepository).createOrUpdate(second);
        assertThat(first.getPassword()).isEqualTo("{erased}");
    }

    private static OrganizationUser user(final UserId userId) {
        return OrganizationUser.of(userId, "test-" + userId.value(), "password", "Test", "User",
                "user@example.com", OrganizationUser.Role.USER, new DepartmentId(1L), null);
    }

    private static ApiKeyEncoder apiKeyEncoder() {
        final ApiKeyProvider apiKeyProvider = new ApiKeyProvider();
        apiKeyProvider.setKey("test-api-key-secret");
        return new ApiEncoderImpl(apiKeyProvider);
    }
}
