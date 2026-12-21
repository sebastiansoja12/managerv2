package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.TestJwtKeys;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.warehouse.auth.domain.exception.AuthenticationErrorException;
import com.warehouse.auth.domain.exception.UserAccessDeniedException;
import com.warehouse.auth.application.port.primary.command.CreateBusinessCustomerUserCommand;
import com.warehouse.auth.application.port.primary.command.CreateOperatorUserCommand;
import com.warehouse.auth.application.port.primary.command.CreateUserCommand;
import com.warehouse.auth.domain.model.RefreshToken;
import com.warehouse.auth.domain.model.RolePermission;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.auth.application.port.secondary.MailServicePort;
import com.warehouse.auth.application.port.secondary.RefreshTokenRepository;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.configuration.JwtProvider;
import com.warehouse.auth.configuration.ApiKeyProvider;
import com.warehouse.auth.application.service.ApiEncoderImpl;
import com.warehouse.auth.application.service.ApiKeyEncoder;
import com.warehouse.auth.application.service.AuthenticationService;
import com.warehouse.auth.application.service.AuthenticationServiceImpl;
import com.warehouse.auth.application.service.DepartmentService;
import com.warehouse.auth.application.service.JwtService;
import com.warehouse.auth.application.service.JwtServiceImpl;
import com.warehouse.auth.domain.service.RefreshTokenGenerator;
import com.warehouse.auth.domain.service.RefreshTokenGeneratorImpl;
import com.warehouse.auth.domain.event.UserEvent;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.application.service.RolePermissionService;
import com.warehouse.auth.application.port.primary.result.AuthenticationResponse;
import com.warehouse.auth.domain.vo.ApiKey;
import com.warehouse.auth.application.port.primary.command.LoginRequest;
import com.warehouse.auth.domain.vo.RolePermissionId;
import com.warehouse.auth.domain.vo.Token;
import com.warehouse.auth.domain.vo.UserResponse;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.auth.infrastructure.adapter.secondary.SecurityContextServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.secondary.PasswordHasherAdapter;
import com.warehouse.auth.application.service.UserRegistrationService;

class AuthenticationPortImplTest {

    private InMemoryUserRepository userRepository;
    private InMemoryRefreshTokenRepository refreshTokenRepository;
    private AuthenticationPortImpl port;
    private JwtService jwtService;
    private ApiKeyEncoder apiKeyEncoder;
    private PasswordEncoder passwordEncoder;
    private FakeDepartmentServicePort departmentServicePort;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        refreshTokenRepository = new InMemoryRefreshTokenRepository();
        passwordEncoder = new BCryptPasswordEncoder();
        departmentServicePort = new FakeDepartmentServicePort();

        final JwtProvider jwtProvider = new JwtProvider();
        jwtProvider.setPrivateKey(TestJwtKeys.privateKey());
        jwtProvider.setPublicKey(TestJwtKeys.publicKey());
        jwtProvider.setExpiration(86400000L);
        jwtProvider.setIssuer("manager-v2");
        jwtProvider.setAudience("manager-v2-gui");

        final ApiKeyProvider apiKeyProvider = new ApiKeyProvider();
        apiKeyProvider.setKey("test-api-key-secret");

        final RolePermissionService rolePermissionService = new TestRolePermissionService();
        final UserEventPublisher userEventPublisher = new RecordingEventPublisher();
        final UserRegistrationService userRegistrationService = new UserRegistrationService(userRepository,
                departmentServicePort, userEventPublisher);
        final RefreshTokenGenerator refreshTokenGenerator = new RefreshTokenGeneratorImpl();
        final AuthenticationService authenticationService = new AuthenticationServiceImpl(
                refreshTokenRepository,
                refreshTokenGenerator,
                userRepository,
                Duration.ofSeconds(60),
                userEventPublisher,
                new SecurityContextServiceAdapter()
        );
        jwtService = new JwtServiceImpl(jwtProvider);
        final DepartmentService departmentService = new DepartmentService(departmentServicePort);
        final MailServicePort mailServicePort = emailNotification -> {
        };
        apiKeyEncoder = new ApiEncoderImpl(apiKeyProvider);
        port = new AuthenticationPortImpl(authenticationService, userRepository, userRegistrationService, jwtService,
                new PasswordHasherAdapter(passwordEncoder),
                departmentService, mailServicePort, apiKeyEncoder, (operatorId, issuedAt, impersonation) -> true,
                rolePermissionService, userEventPublisher, new SecurityContextServiceAdapter());
    }

    @Test
    void shouldLoginWithRealServices() {
        givenUser("s-soja", "raw-password", OrganizationUser.Role.ADMIN, OperatorId.of(100L));

        final AuthenticationResponse response = port.login(new LoginRequest("s-soja", "raw-password"));

        assertThat(response.accessToken()).isNotEmpty();
        assertThat(response.refreshToken()).isNotEmpty();
        assertThat(jwtService.extractUsername(response.accessToken())).isEqualTo("s-soja");
        assertThat(refreshTokenRepository.find(response.refreshToken())).isPresent();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldRejectLoginForBusinessCustomer() {
        givenUser("shop-1234567890", "raw-password", OrganizationUser.Role.BUSINESS_CUSTOMER, OperatorId.of(100L));

        final AuthenticationErrorException exception = assertThrows(AuthenticationErrorException.class,
                () -> port.login(new LoginRequest("shop-1234567890", "raw-password")));

        assertThat(exception.getMessage()).isEqualTo("Invalid username or password");
        assertThat(refreshTokenRepository.refreshTokens).isEmpty();
    }

    @Test
    void shouldCreateBusinessCustomerUserInCreatorDepartmentWithoutUsableApiKey() {
        givenUser("manager", "raw-password", OrganizationUser.Role.MANAGER, OperatorId.of(100L));
        SecurityContextHolder.getContext().setAuthentication(new UsernameTenantPasswordAuthenticationToken(
                new UserId(1L), OperatorId.of(100L), new DepartmentId(10L), null, List.of()));

        final UserId userId = port.createBusinessCustomerUser(new CreateBusinessCustomerUserCommand(
                "shop-1234567890", "Sklep ABC", "faktury@sklep.pl", "pl"));

        final OrganizationUser createdUser = userRepository.findByUsername("shop-1234567890");
        assertThat(createdUser.getUserId()).isEqualTo(userId);
        assertThat(createdUser.getRole()).isEqualTo(OrganizationUser.Role.BUSINESS_CUSTOMER);
        assertThat(createdUser.isBusinessCustomer()).isTrue();
        assertThat(createdUser.operatorId()).isEqualTo(OperatorId.of(100L));
        assertThat(createdUser.getDepartmentId()).isEqualTo(new DepartmentId(10L));
        assertThat(createdUser.getLanguage()).isEqualTo("pl");
        assertThat(createdUser.getEmail()).isEqualTo("faktury@sklep.pl");
        assertThat(createdUser.getPassword()).isNotBlank();
        assertThat(passwordEncoder.matches("", createdUser.getPassword())).isFalse();
        assertThat(createdUser.canAuthenticateWithApiKey()).isFalse();
        assertThat(createdUser.getPermissions()).isEmpty();
    }

    @Test
    void shouldRejectBusinessCustomerCreationByUserLevel() {
        givenUser("clerk", "raw-password", OrganizationUser.Role.USER, OperatorId.of(100L));
        SecurityContextHolder.getContext().setAuthentication(new UsernameTenantPasswordAuthenticationToken(
                new UserId(1L), OperatorId.of(100L), new DepartmentId(10L), null, List.of()));

        assertThrows(UserAccessDeniedException.class, () -> port.createBusinessCustomerUser(
                new CreateBusinessCustomerUserCommand("shop-1234567890", "Sklep ABC", "faktury@sklep.pl", "pl")));

        assertThat(userRepository.findByUsername("shop-1234567890")).isNull();
    }

    @Test
    void shouldRejectLoginWithInvalidPassword() {
        givenUser("s-soja", "raw-password", OrganizationUser.Role.USER, OperatorId.of(100L));

        assertThrows(AuthenticationErrorException.class,
                () -> port.login(new LoginRequest("s-soja", "bad-password")));
    }

    @Test
    void shouldRefreshAndRotateRefreshTokenWithRealServices() {
        givenUser("s-soja", "raw-password", OrganizationUser.Role.MANAGER, OperatorId.of(100L));
        final AuthenticationResponse loginResponse = port.login(new LoginRequest("s-soja", "raw-password"));

        final AuthenticationResponse refreshResponse = port.refresh(loginResponse.refreshToken());

        assertThat(refreshResponse.accessToken()).isNotEmpty();
        assertThat(jwtService.extractUsername(refreshResponse.accessToken())).isEqualTo("s-soja");
        assertThat(refreshResponse.refreshToken()).isNotEqualTo(loginResponse.refreshToken());
        assertThat(refreshTokenRepository.find(loginResponse.refreshToken()).orElseThrow().getExpiryDate())
                .isBefore(LocalDateTime.now().plusSeconds(61));
        assertThat(refreshTokenRepository.find(refreshResponse.refreshToken())).isPresent();
    }

    @Test
    void shouldAllowConcurrentRefreshWithRotatedTokenWithinGracePeriod() {
        givenUser("s-soja", "raw-password", OrganizationUser.Role.MANAGER, OperatorId.of(100L));
        final AuthenticationResponse loginResponse = port.login(new LoginRequest("s-soja", "raw-password"));

        final AuthenticationResponse firstRefresh = port.refresh(loginResponse.refreshToken());
        final AuthenticationResponse secondRefresh = port.refresh(loginResponse.refreshToken());

        assertThat(secondRefresh.refreshToken()).isNotEqualTo(firstRefresh.refreshToken());
        assertThat(refreshTokenRepository.find(firstRefresh.refreshToken())).isPresent();
        assertThat(refreshTokenRepository.find(secondRefresh.refreshToken())).isPresent();
    }

    @Test
    void shouldRejectRotatedTokenAfterGracePeriod() {
        givenUser("s-soja", "raw-password", OrganizationUser.Role.MANAGER, OperatorId.of(100L));
        final AuthenticationResponse loginResponse = port.login(new LoginRequest("s-soja", "raw-password"));
        port.refresh(loginResponse.refreshToken());

        refreshTokenRepository.find(loginResponse.refreshToken()).orElseThrow()
                .setExpiryDate(LocalDateTime.now().minusSeconds(1));

        assertThrows(AuthenticationErrorException.class, () -> port.refresh(loginResponse.refreshToken()));
    }

    @Test
    void shouldCreateOperatorUserInOperatorContextFromCommand() {
        final CreateOperatorUserCommand command = new CreateOperatorUserCommand(
                OperatorId.of(123L),
                "Sebastian",
                "Soja",
                "operator-user",
                "sebastian@test.pl",
                "SUPPLIER",
                new DepartmentCode("TST"),
                "PL"
        );

        final UserId userId = port.createOperatorUser(command);

        final OrganizationUser createdUser = userRepository.findByUsername("operator-user");
        assertThat(userId).isEqualTo(createdUser.getUserId());
        assertThat(createdUser.operatorId()).isEqualTo(OperatorId.of(123L));
        assertThat(createdUser.getRole()).isEqualTo(OrganizationUser.Role.SUPPLIER);
        assertThat(createdUser.getPassword()).isNotBlank();
        assertThat(createdUser.getDepartmentId()).isEqualTo(new DepartmentId(10L));
        assertThat(createdUser.getApiKey()).isNotNull();
        assertThat(createdUser.getApiKey()).isNotEqualTo("dummy");
        assertThat(createdUser.getApiKey()).doesNotContain("operator-user");
        assertThat(createdUser.getApiKey()).isEqualTo(
                apiKeyEncoder.decode(new ApiKey(userId, "operator-user")).key()
        );
    }

    @Test
    void shouldRejectCreateUserWhenDepartmentDoesNotExist() {
        departmentServicePort.setDepartmentExists(false);
        final CreateUserCommand command = new CreateUserCommand(
                "Sebastian",
                "Soja",
                "operator-user",
                "sebastian@test.pl",
                "USER",
                new DepartmentCode("MISSING"),
                "PL"
        );

        assertThrows(AuthenticationErrorException.class, () -> port.createUser(command));
    }

    private void givenUser(final String username,
                           final String rawPassword,
                           final OrganizationUser.Role role,
                           final OperatorId operatorId) {
        final OrganizationUser user = OrganizationUser.createWithRole(
                new UserId((long) userRepository.users.size() + 1),
                username,
                passwordEncoder.encode(rawPassword),
                "Sebastian",
                "Soja",
                username + "@test.pl",
                role,
                new TestRolePermissionService().findForRole(role),
                new DepartmentId(10L),
                "api-key-" + username,
                "PL"
        );
        user.assignOperator(operatorId);
        userRepository.createOrUpdate(user);
    }

    private static final class InMemoryUserRepository implements UserRepository {
        private final Map<String, OrganizationUser> users = new HashMap<>();
        private final Map<UserId, String> secrets = new HashMap<>();

        @Override
        public void createOrUpdate(final OrganizationUser user) {
            users.put(user.getUsername(), user);
        }

        @Override
        public void saveApiKey(final OrganizationUser user, final String secret) {
            createOrUpdate(user);
            secrets.put(user.getUserId(), secret);
        }

        @Override
        public Optional<String> findApiKeySecret(final UserId userId) {
            return Optional.ofNullable(secrets.get(userId));
        }

        @Override
        public OrganizationUser findByUsername(final String username) {
            return users.get(username);
        }

        @Override
        public Optional<OrganizationUser> findByApiKeyHash(final String apiKeyHash) {
            return users.values().stream()
                    .filter(user -> apiKeyHash.equals(user.getApiKey()))
                    .findFirst();
        }

        @Override
        public OrganizationUser findById(final UserId userId) {
            return users.values().stream()
                    .filter(user -> userId.equals(user.getUserId()))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public Optional<OrganizationUser> findByIdInOperator(final UserId userId, final OperatorId operatorId) {
            return Optional.ofNullable(findById(userId))
                    .filter(user -> operatorId.equals(user.operatorId()));
        }

        @Override
        public List<OrganizationUser> findAll() {
            return new ArrayList<>(users.values());
        }

        @Override
        public List<UserId> findAllActiveUsersByDepartmentId(final DepartmentId departmentId) {
            return users.values().stream()
                    .filter(user -> departmentId.equals(user.getDepartmentId()))
                    .filter(user -> !Boolean.TRUE.equals(user.isDeleted()))
                    .map(OrganizationUser::getUserId)
                    .toList();
        }

        @Override
        public OrganizationUser findByEmail(final String email) {
            return users.values().stream()
                    .filter(user -> email.equals(user.getEmail()))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public UserId findInitialUser() {
            return users.values().stream()
                    .filter(OrganizationUser::isInitial)
                    .map(OrganizationUser::getUserId)
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public Optional<OrganizationUser> findActiveSuperadmin(final OperatorId operatorId) {
            return users.values().stream()
                    .filter(user -> OrganizationUser.Role.SUPERADMIN.equals(user.getRole()))
                    .filter(user -> operatorId.equals(user.operatorId()))
                    .findFirst();
        }

        @Override
        public List<UserId> findActiveSuperadminIds(final OperatorId operatorId) {
            return users.values().stream()
                    .filter(user -> OrganizationUser.Role.SUPERADMIN.equals(user.getRole()))
                    .filter(user -> operatorId.equals(user.operatorId()))
                    .map(OrganizationUser::getUserId)
                    .toList();
        }
    }

    private static final class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
        private final Map<String, RefreshToken> refreshTokens = new HashMap<>();

        @Override
        public Token save(final RefreshToken refreshToken) {
            refreshToken.setCreatedDate(LocalDateTime.now());
            refreshToken.setExpiryDate(LocalDateTime.now().plusDays(1));
            refreshTokens.put(refreshToken.getToken(), refreshToken);
            return new Token(refreshToken.getToken());
        }

        @Override
        public Optional<RefreshToken> find(final String token) {
            return Optional.ofNullable(refreshTokens.get(token));
        }

        @Override
        public void delete(final String refreshToken) {
            refreshTokens.remove(refreshToken);
        }

        @Override
        public void deleteAllByUsername(final String username) {
            refreshTokens.values().removeIf(token -> username.equals(token.getUsername()));
        }

        @Override
        public void expireAt(final String refreshToken, final LocalDateTime expiryDate) {
            final RefreshToken token = refreshTokens.get(refreshToken);
            if (token != null && token.getExpiryDate().isAfter(expiryDate)) {
                token.setExpiryDate(expiryDate);
            }
        }

        @Override
        public void delete(final LocalDateTime time) {
            refreshTokens.values().removeIf(refreshToken -> !refreshToken.getExpiryDate().isAfter(time));
        }
    }

    private static final class FakeDepartmentServicePort implements DepartmentServicePort {
        private boolean departmentExists = true;

        @Override
        public Boolean departmentExists(final DepartmentCode departmentCode) {
            return departmentExists;
        }

        @Override
        public Boolean departmentExists(final DepartmentId departmentId, final OperatorId operatorId) {
            return departmentExists;
        }

        @Override
        public DepartmentId getDepartmentId(final DepartmentCode departmentCode) {
            return new DepartmentId(10L);
        }

        @Override
        public DepartmentCode getDepartmentCode(final DepartmentId departmentId) {
            return new DepartmentCode("TST");
        }

        private void setDepartmentExists(final boolean departmentExists) {
            this.departmentExists = departmentExists;
        }
    }

    private static final class TestRolePermissionService implements RolePermissionService {

        @Override
        public RolePermission findByName(final String name) {
            return permission(UserPermission.valueOf(name));
        }

        @Override
        public Set<RolePermission> findAllAdminPermissions() {
            return Set.of(permission(UserPermission.ROLE_ADMIN_UPDATE));
        }

        @Override
        public Set<RolePermission> findAllManagerPermissions() {
            return Set.of(permission(UserPermission.ROLE_MANAGER_UPDATE));
        }

        @Override
        public Set<RolePermission> findAllSupplierPermissions() {
            return Set.of(permission(UserPermission.ROLE_SUPPLIER_UPDATE));
        }

        @Override
        public Set<RolePermission> findForRole(final OrganizationUser.Role role) {
            return switch (role) {
                case SUPERADMIN, ADMIN -> findAllAdminPermissions();
                case MANAGER -> findAllManagerPermissions();
                case SUPPLIER -> findAllSupplierPermissions();
                case USER, BUSINESS_CUSTOMER, WAREHOUSE -> Set.of();
            };
        }

        private RolePermission permission(final UserPermission permission) {
            return new RolePermission(new RolePermissionId((long) permission.ordinal() + 1), permission);
        }
    }

    private static final class RecordingEventPublisher implements UserEventPublisher {
        @Override
        public void publish(final UserEvent event) {
        }
    }
}
