package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.secondary.PasswordHasher;
import com.warehouse.auth.application.port.secondary.SecurityContextServicePort;

import com.warehouse.auth.domain.event.UserInvitationRequestedEvent;
import com.warehouse.auth.domain.exception.AuthenticationErrorException;
import com.warehouse.auth.domain.exception.UserAccessDeniedException;
import com.warehouse.auth.application.port.primary.command.AdminCreateRequest;
import com.warehouse.auth.application.port.primary.command.CreateBusinessCustomerUserCommand;
import com.warehouse.auth.application.port.primary.command.CreateOperatorUserCommand;
import com.warehouse.auth.application.port.primary.command.CreateSupplierUserCommand;
import com.warehouse.auth.application.port.primary.command.CreateUserCommand;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.application.port.primary.command.RegisterRequest;
import com.warehouse.auth.application.port.secondary.MailServicePort;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.application.service.RolePermissionService;
import com.warehouse.auth.application.service.ApiKeyEncoder;
import com.warehouse.auth.application.service.AuthenticationService;
import com.warehouse.auth.application.service.DepartmentService;
import com.warehouse.auth.application.service.JwtService;
import com.warehouse.auth.application.service.OperatorAccessPolicy;
import com.warehouse.auth.application.service.RandomPasswordService;
import com.warehouse.auth.application.service.RandomUsernameService;
import com.warehouse.auth.application.service.RolePermissionService;
import com.warehouse.auth.application.port.primary.result.AuthenticationResponse;
import com.warehouse.auth.application.port.primary.command.LoginRequest;
import com.warehouse.auth.application.port.primary.result.LoginResponse;
import com.warehouse.auth.application.port.primary.result.RegisterResponse;
import com.warehouse.auth.domain.vo.UsernamePasswordAuthentication;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.application.service.UserRegistrationService;


public class AuthenticationPortImpl implements AuthenticationPort {

    private final AuthenticationService authenticationService;

    private final UserRepository userRepository;

    private final UserRegistrationService userRegistrationService;

    private final JwtService jwtService;

    private final PasswordHasher passwordHasher;

    private final DepartmentService departmentService;

    private final MailServicePort mailServicePort;

    private final ApiKeyEncoder apiKeyEncoder;

    private final OperatorAccessPolicy operatorAccessPolicy;

    private final RolePermissionService rolePermissionService;

    private final UserEventPublisher userEventPublisher;

    private final SecurityContextServicePort securityContextServicePort;

    public AuthenticationPortImpl(final AuthenticationService authenticationService,
                                  final UserRepository userRepository,
                                  final UserRegistrationService userRegistrationService,
                                  final JwtService jwtService,
                                  final PasswordHasher passwordHasher,
                                  final DepartmentService departmentService,
                                  final MailServicePort mailServicePort,
                                  final ApiKeyEncoder apiKeyEncoder,
                                  final OperatorAccessPolicy operatorAccessPolicy,
                                  final RolePermissionService rolePermissionService,
                                  final UserEventPublisher userEventPublisher,
                                  final SecurityContextServicePort securityContextServicePort) {
        this.rolePermissionService = rolePermissionService;
        this.userEventPublisher = userEventPublisher;
        this.securityContextServicePort = securityContextServicePort;
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.userRegistrationService = userRegistrationService;
        this.jwtService = jwtService;
        this.passwordHasher = passwordHasher;
        this.departmentService = departmentService;
        this.mailServicePort = mailServicePort;
        this.apiKeyEncoder = apiKeyEncoder;
        this.operatorAccessPolicy = operatorAccessPolicy;
    }

    @Override
    public AuthenticationResponse login(final LoginRequest loginRequest) {
        final OrganizationUser user = userRepository.findByUsername(loginRequest.username());

        if (user == null || user.isDeleted() || user.isBusinessCustomer()) {
            throw new AuthenticationErrorException("Invalid username or password");
        } else if (!passwordHasher.matches(loginRequest.password(), user.getPassword())) {
            throw new AuthenticationErrorException("Invalid username or password");
        } else if (!departmentService.existsByDepartmentId(user.getDepartmentId(), user.operatorId())) {
            throw new AuthenticationErrorException("Invalid username or password");
        } else if (!operatorAccessPolicy.allowsAccess(user.operatorId(), java.time.Instant.now(), false)) {
            throw new AuthenticationErrorException("Operator access is blocked");
        }

        final String accessToken = jwtService.generateToken(user);

        final LoginResponse loginResponse = authenticationService.login(
                UsernamePasswordAuthentication.from(user));

        return new AuthenticationResponse(accessToken, loginResponse.refreshToken().value());
    }

    @Override
    public AuthenticationResponse refresh(final String refreshToken) {
        final LoginResponse loginResponse = authenticationService.refresh(refreshToken);
        final OrganizationUser user = userRepository.findByUsername(loginResponse.username());
        if (user.isBusinessCustomer()) {
            authenticationService.logout(loginResponse.refreshToken().value());
            throw new AuthenticationErrorException("Invalid refresh token");
        }
        if (!operatorAccessPolicy.allowsAccess(user.operatorId(), java.time.Instant.now(), false)) {
            authenticationService.logout(loginResponse.refreshToken().value());
            throw new AuthenticationErrorException("Operator access is blocked");
        }
        final String accessToken = jwtService.generateToken(user);
        return new AuthenticationResponse(accessToken, loginResponse.refreshToken().value());
    }

    @Override
    public RegisterResponse signup(final RegisterRequest request) {

        final UserId userId = this.userRegistrationService.nextUserId();

        final String username = request.getUsername();

        final String password = this.passwordHasher.hash(request.getPassword());

        final String email = request.getEmail();

        final String firstName = request.getFirstName();

        final String lastName = request.getLastName();

        final OrganizationUser.Role role = mapRole(request.getRole());

        if (OrganizationUser.Role.SUPERADMIN.equals(role)) {
            throw new AuthenticationErrorException("Superadmin cannot be registered through signup");
        }

        final DepartmentCode departmentCode = request.getDepartmentCode();

        final String language = request.getLanguage();

        validateDepartmentCode(departmentCode);
        final DepartmentId departmentId = departmentService.getDepartmentId(departmentCode);
        final OrganizationUser currentUser = userRepository.findById(authenticationService.currentUserId());
        if (!currentUser.canAssignRole(role) || !currentUser.canAccessDepartment(departmentId)) {
            throw new UserAccessDeniedException("Current user cannot create user with role " + role
                    + " in department " + departmentCode.getValue());
        }

        final OrganizationUser user = OrganizationUser.createWithRole(
                userId, username, password, firstName, lastName, email, role, rolePermissionService.findForRole(role), departmentId,
                apiKeyEncoder.encode(userId, username).key(), language
        );

        return userRegistrationService.register(user);
    }

    @Override
    public UserId createUser(final CreateUserCommand command) {
        final UserId userId = userRegistrationService.nextUserId();
        final OrganizationUser.Role role = mapRole(command.role());
        final String password = passwordHasher.hash(RandomPasswordService.generatePassword(32, true, true, true));
        validateDepartmentCode(command.departmentCode());
        final DepartmentId departmentId = departmentService.getDepartmentId(command.departmentCode());
        final OrganizationUser currentUser = userRepository.findById(authenticationService.currentUserId());
        if (!currentUser.canAssignRole(role) || !currentUser.canAccessDepartment(departmentId)) {
            throw new UserAccessDeniedException("Current user cannot create user with role " + role
                    + " in department " + command.departmentCode().getValue());
        }
        final OrganizationUser user = OrganizationUser.createWithRole(
                userId,
                command.username(),
                password,
                command.firstName(),
                command.lastName(),
                command.email(),
                role,
                rolePermissionService.findForRole(role),
                departmentId,
                apiKeyEncoder.encode(userId, command.username()).key(),
                command.language()
        );
        userRegistrationService.register(user);
        requestInvitation(user);
        return userId;
    }

    @Override
    public UserId createOperatorUser(final CreateOperatorUserCommand command) {
        final UserId userId = userRegistrationService.nextUserId();
        final String password = passwordHasher.hash(RandomPasswordService.generatePassword(32, true, true, true));
        final OrganizationUser.Role role = mapRole(command.role());
        validateDepartmentCode(command.departmentCode());
        final DepartmentId departmentId = departmentService.getDepartmentId(command.departmentCode());
        final OrganizationUser user = OrganizationUser.createWithRole(
                userId,
                command.username(),
                password,
                command.firstName(),
                command.lastName(),
                command.email(),
                role,
                rolePermissionService.findForRole(role),
                departmentId,
                apiKeyEncoder.encode(userId, command.username()).key(),
                command.language()
        );
        user.assignOperator(command.operatorId());
        userRegistrationService.register(user);
        requestInvitation(user);
        return userId;
    }

    private void requestInvitation(final OrganizationUser user) {
        userEventPublisher.publish(new UserInvitationRequestedEvent(user.getUserId(), user.getUsername(),
                user.getFirstName(), user.getEmail(), user.getLanguage()));
    }

    @Override
    public UserId createSupplierUser(final CreateSupplierUserCommand command) {
        final UserId userId = userRegistrationService.nextUserId();
        final String password = passwordHasher.hash(RandomPasswordService.generatePassword(32, true, true, true));
        final OrganizationUser user = OrganizationUser.createWithRole(
                userId,
                command.username(),
                password,
                command.firstName(),
                command.lastName(),
                command.email(),
                OrganizationUser.Role.SUPPLIER,
                rolePermissionService.findForRole(OrganizationUser.Role.SUPPLIER),
                command.departmentId(),
                apiKeyEncoder.encode(userId, command.username()).key(),
                command.language()
        );
        userRegistrationService.register(user);
        return userId;
    }

    @Override
    public UserId createBusinessCustomerUser(final CreateBusinessCustomerUserCommand command) {
        final OrganizationUser creator = userRepository.findById(authenticationService.currentUserId());
        if (!creator.canAssignRole(OrganizationUser.Role.BUSINESS_CUSTOMER)) {
            throw new UserAccessDeniedException("Current user cannot create a business customer");
        }
        final UserId userId = userRegistrationService.nextUserId();
        final String password = passwordHasher.hash(RandomPasswordService.generatePassword(32, true, true, true));
        final OrganizationUser user = OrganizationUser.createWithRole(
                userId,
                command.username(),
                password,
                command.name(),
                "",
                command.email(),
                OrganizationUser.Role.BUSINESS_CUSTOMER,
                rolePermissionService.findForRole(OrganizationUser.Role.BUSINESS_CUSTOMER),
                creator.getDepartmentId(),
                null,
                command.language()
        );
        user.assignOperator(creator.operatorId());
        userRegistrationService.register(user);
        return userId;
    }

    @Override
    public UserId createAdminUser(final AdminCreateRequest request) {

        final UserId userId = this.userRegistrationService.nextUserId();

        final String username = RandomUsernameService.generateUsername(6, 15, true);

        final String password = this.passwordHasher.hash(RandomPasswordService.generatePassword(10, true, true, true));

        final String email = request.getEmail();

        final String firstName = "ADMIN";

        final String lastName = "ADMIN";

        final DepartmentCode departmentCode = request.getDepartmentCode();

        final String language = request.getLanguage();

        validateDepartmentCode(departmentCode);
        final DepartmentId departmentId = departmentService.getDepartmentId(departmentCode);

        final OrganizationUser user = OrganizationUser.createAdmin(userId, username, password, firstName, lastName, email,
                rolePermissionService.findForRole(OrganizationUser.Role.ADMIN), departmentId,
                language, apiKeyEncoder.encode(userId, username).key());

        this.userRegistrationService.register(user);

        return userId;
    }

    @Override
    public void logout(final String refreshToken) {
        this.authenticationService.logout(refreshToken);

        this.securityContextServicePort.clear();
    }

    @Override
    public void initiatePasswordReset(final String email) {
        final OrganizationUser user = this.userRepository.findByEmail(email);
        if (user == null) {
            throw new AuthenticationErrorException("User with email " + email + " does not exist");
        }

    }

    private OrganizationUser.Role mapRole(final String value) {
        final String role = value.toUpperCase();
        return switch (role) {
            case "SUPERADMIN" -> OrganizationUser.Role.SUPERADMIN;
            case "ADMIN" -> OrganizationUser.Role.ADMIN;
            case "MANAGER" -> OrganizationUser.Role.MANAGER;
            case "SUPPLIER" -> OrganizationUser.Role.SUPPLIER;
            case "WAREHOUSE" -> OrganizationUser.Role.WAREHOUSE;
            default -> OrganizationUser.Role.USER;
        };
    }

    private void validateDepartmentCode(final DepartmentCode departmentCode) {
        if (!this.departmentService.existsByDepartmentCode(departmentCode)) {
            throw new AuthenticationErrorException("Department with code " + departmentCode + " does not exist");
        }
    }

}
