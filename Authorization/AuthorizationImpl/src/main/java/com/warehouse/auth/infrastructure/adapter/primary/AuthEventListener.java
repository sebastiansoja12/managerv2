package com.warehouse.auth.infrastructure.adapter.primary;

import com.warehouse.auth.application.service.RolePermissionService;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.warehouse.auth.event.OperatorCreatedEvent;
import com.warehouse.auth.application.port.primary.command.AdminCreateRequest;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.application.port.primary.AuthenticationPort;
import com.warehouse.auth.application.service.ApiKeyEncoder;
import com.warehouse.auth.application.service.JwtService;
import com.warehouse.auth.application.service.DepartmentService;
import com.warehouse.auth.infrastructure.adapter.primary.event.AdminUserCommand;
import com.warehouse.auth.infrastructure.dto.RegisteringUserDto;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.warehouse.auth.application.service.UserRegistrationService;

@Component
public class AuthEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuthEventListener.class);

    private final AuthenticationPort authenticationPort;

    private final UserRegistrationService userRegistrationService;

    private final JwtService jwtService;

    private final PasswordEncoder passwordEncoder;

    private final ApiKeyEncoder apiKeyEncoder;

    private final DepartmentService departmentService;

    private final RolePermissionService rolePermissionService;

    public AuthEventListener(final AuthenticationPort authenticationPort,
                             final UserRegistrationService userRegistrationService,
                             final JwtService jwtService,
                             final PasswordEncoder passwordEncoder,
                             final ApiKeyEncoder apiKeyEncoder,
                             final DepartmentService departmentService,
                             final RolePermissionService rolePermissionService) {
        this.rolePermissionService = rolePermissionService;
        this.authenticationPort = authenticationPort;
        this.userRegistrationService = userRegistrationService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.apiKeyEncoder = apiKeyEncoder;
        this.departmentService = departmentService;
    }

    @EventListener
    public void handle(final AdminUserCommand command) {
        final AdminCreateRequest request = new AdminCreateRequest(command.getDepartmentCode(),
                command.getEmail(), command.getTelephoneNumber(), command.getLanguage().name());
        final UserId userId = this.authenticationPort.createAdminUser(request);
        command.getAdminCreatedId().accept(userId);
        log.info("Admin user created: {}", userId.getValue());
    }

    @EventListener
    public void handle(final OperatorCreatedEvent event) {
        final RegisteringUserDto registeringUser = event.getRegisteringUser();
        final DepartmentCode departmentCode = new DepartmentCode(registeringUser.departmentCode().value());
        final OperatorId operatorId = OperatorId.of(registeringUser.operatorId().value());
        final UserId userId = userRegistrationService.nextUserId();
        final String password = passwordEncoder.encode(registeringUser.password());
        final String apiKey = apiKeyEncoder.encode(userId, registeringUser.username()).key();
        event.getBeforeUserCreated().accept(userId);
        final DepartmentId departmentId = departmentService.getDepartmentId(departmentCode);

        final OrganizationUser user = OrganizationUser.createSuperadmin(userId, registeringUser.username(), password, registeringUser.firstName(),
                registeringUser.lastName(), registeringUser.email(),
                rolePermissionService.findForRole(OrganizationUser.Role.SUPERADMIN), departmentId,
                registeringUser.language(), apiKey);
        user.assignOperator(operatorId);
        user.markAsInitial();

        userRegistrationService.register(user);
        event.getUserCreatedId().accept(userId);
        log.info("Operator admin user created: {} for operator {}", userId.getValue(), operatorId.getValue());
    }

}
