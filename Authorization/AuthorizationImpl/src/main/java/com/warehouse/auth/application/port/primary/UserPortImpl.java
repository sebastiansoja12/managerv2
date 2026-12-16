package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.domain.exception.UserAccessDeniedException;
import com.warehouse.auth.domain.helper.Result;
import com.warehouse.auth.domain.vo.FullNameChangeCommand;
import com.warehouse.auth.domain.model.RolePermission;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.vo.UpdateUserCommand;
import com.warehouse.auth.application.service.ApiKeyEncoder;
import com.warehouse.auth.application.service.AuthenticationService;
import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.application.service.RolePermissionService;
import com.warehouse.auth.domain.event.UserChangedEvent;
import com.warehouse.auth.domain.event.UserFullNameChangedEvent;
import com.warehouse.auth.domain.event.UserRoleAddedEvent;
import com.warehouse.auth.domain.event.UserRoleChangedEvent;
import com.warehouse.auth.domain.event.UserRoleRemovedEvent;
import com.warehouse.commonassets.identificator.McpKeyId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.auth.domain.vo.UserDepartmentUpdateRequest;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UserPortImpl implements UserPort {

    private static final Logger log = LoggerFactory.getLogger(UserPortImpl.class);

    private static final int API_KEY_SIZE_BYTES = 32;

    private static final String ERASED_PASSWORD = "{erased}";

    private final UserRepository userRepository;

    private final DepartmentServicePort departmentServicePort;

    private final RolePermissionService rolePermissionService;

    private final UserEventPublisher userEventPublisher;

    private final AuthenticationService authenticationService;

    private final ApiKeyEncoder apiKeyEncoder;

    private final SecureRandom secureRandom;

    public UserPortImpl(final UserRepository userRepository,
                        final DepartmentServicePort departmentServicePort,
                        final RolePermissionService rolePermissionService,
                        final UserEventPublisher userEventPublisher,
                        final AuthenticationService authenticationService,
                        final ApiKeyEncoder apiKeyEncoder) {
        this.userRepository = userRepository;
        this.departmentServicePort = departmentServicePort;
        this.rolePermissionService = rolePermissionService;
        this.userEventPublisher = userEventPublisher;
        this.authenticationService = authenticationService;
        this.apiKeyEncoder = apiKeyEncoder;
        this.secureRandom = new SecureRandom();
    }

    @Override
    public OrganizationUser findUser(final String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public OrganizationUser findUserInCurrentDepartment(final String username) {
        final OrganizationUser user = userRepository.findByUsername(username);
        if (user != null && !currentUser().canAccessDepartment(user.getDepartmentId())) {
            throw new UserAccessDeniedException("User belongs to another department");
        }
        return user;
    }

    @Override
    public List<OrganizationUser> findAll() {
        return userRepository.findAll();
    }

    @Override
    public List<OrganizationUser> findAllInCurrentDepartment() {
        final OrganizationUser currentUser = currentUser();
        return userRepository.findAll()
                .stream()
                .filter(user -> !user.isBusinessCustomer())
                .filter(user -> currentUser.canAccessDepartment(user.getDepartmentId()))
                .toList();
    }

    @Override
    public OrganizationUser findUser(final UserId userId) {
        return userRepository.findById(userId);
    }

    @Override
    public Optional<OrganizationUser> findUserInOperator(final UserId userId, final OperatorId operatorId) {
        return userRepository.findByIdInOperator(userId, operatorId);
    }

    @Override
    public Optional<OrganizationUser> findByApiKeyHash(final String apiKeyHash) {
        return userRepository.findByApiKeyHash(apiKeyHash);
    }

    @Override
    public UserId findInitialUser() {
        return userRepository.findInitialUser();
    }

    @Override
    public OrganizationUser update(final UpdateUserCommand command) {
        final OrganizationUser currentUser = currentUser();
        final OrganizationUser user = userRepository.findById(command.userId());
        requireManageable(currentUser, user);
        final DepartmentId departmentId = departmentServicePort.getDepartmentId(command.departmentCode());
        if (!currentUser.canAccessDepartment(departmentId)) {
            throw new UserAccessDeniedException("User cannot be moved outside of current user department scope");
        }
        user.update(command, departmentId);
        userRepository.createOrUpdate(user);
        userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
        return user;
    }

    @Override
    public void changePassword(final UserId userId, final String encodedPassword) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.changePassword(encodedPassword);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
        this.authenticationService.revokeSessions(user.getUsername());
    }

    @Override
    public void changeLanguage(final UserId userId, final String language) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.changeLanguage(language);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
    }

    @Override
    public String revealApiKey(final UserId userId) {
        if (!userId.equals(this.authenticationService.currentUserId())) {
            throw new ProblemDetailsException(ProblemCode.API_KEY_REVEAL_FORBIDDEN, 403,
                    "Only your own API key can be revealed");
        }
        final OrganizationUser user = this.userRepository.findById(userId);
        if (user == null || !user.canAuthenticateWithApiKey()) {
            throw new ProblemDetailsException(ProblemCode.API_KEY_NOT_FOUND, 404, "Active API key was not found");
        }
        return this.userRepository.findApiKeySecret(userId).orElseThrow(() -> new ProblemDetailsException(ProblemCode.API_KEY_NOT_REVEALABLE, 409,
                "This API key was stored as a hash only. Generate a new key to enable revealing it."));
    }

    @Override
    public String regenerateApiKey(final UserId userId) {
        final String apiKey = generateApiKey();
        final OrganizationUser user = this.userRepository.findById(userId);
        user.issueApiKey(this.apiKeyEncoder.encode(userId, apiKey).key(), Instant.now());
        this.userRepository.saveApiKey(user, apiKey);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
        return apiKey;
    }

    @Override
    public String regenerateBusinessCustomerApiKey(final UserId userId) {
        final OrganizationUser user = userRepository.findById(userId);
        final OrganizationUser currentUser = currentUser();
        if (user == null || !user.isBusinessCustomer()
                || !Objects.equals(currentUser.operatorId(), user.operatorId())
                || !currentUser.canAssignRole(OrganizationUser.Role.BUSINESS_CUSTOMER)) {
            throw new UserAccessDeniedException("Current user cannot regenerate the API key of this business customer");
        }
        return regenerateApiKey(userId);
    }

    @Override
    public void deleteApiKey(final UserId userId) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.changeApiKey(null);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
    }

    private String generateApiKey() {
        final byte[] randomBytes = new byte[API_KEY_SIZE_BYTES];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    @Override
    public void changeRole(final UserId userId, final OrganizationUser.Role role) {
        final OrganizationUser currentUser = currentUser();
        final OrganizationUser user = userRepository.findById(userId);
        requireManageable(currentUser, user);
        if (!currentUser.canAssignRole(role)) {
            throw new UserAccessDeniedException("Role " + role + " cannot be assigned by current user");
        }
        final OrganizationUser changed = user.changeRole(role, this.rolePermissionService.findForRole(role));
        this.userRepository.createOrUpdate(changed);
        this.userEventPublisher.publish(new UserChangedEvent(changed.snapshot()));
        this.userEventPublisher.publish(new UserRoleChangedEvent(changed.snapshot()));
    }

    @Override
    public void changeAdminDepartmentInfo(final UserDepartmentUpdateRequest request) {
        final OrganizationUser user = this.userRepository.findById(request.userId());
        user.updateUserInfo(request);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
    }

    @Override
    public Result<Void, String> addPermission(final UserId userIdToModify, final String permission) {

        final UserId currentlyLoggedUser = authenticationService.currentUserId();

        if (userIdToModify.equals(currentlyLoggedUser)) {
            return Result.failure("You cannot add permission to yourself");
        }

        final RolePermission rolePermission = new RolePermission(UserPermission.valueOf(permission));

        final OrganizationUser user = this.userRepository.findById(userIdToModify);
        requireManageable(currentUser(), user);

        if (rolePermission.isAdmin() && !user.isAdmin()) {
            return Result.failure("UserPermission " + permission + " cannot be assigned to nonadmin user");
        }

        user.addPermission(this.rolePermissionService.findByName(permission));
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserRoleAddedEvent(user.snapshot()));

        return Result.success();
    }

    @Override
    public Result<Void, String> removePermission(final UserId userIdToModify, final String permission) {

        final UserId currentlyLoggedUser = authenticationService.currentUserId();

        if (userIdToModify.equals(currentlyLoggedUser)) {
            return Result.failure("You cannot remove permission for yourself");
        }

        final OrganizationUser user = this.userRepository.findById(userIdToModify);
        requireManageable(currentUser(), user);

        user.removePermission(this.rolePermissionService.findByName(permission));
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserRoleRemovedEvent(user.snapshot()));

        return Result.success();
    }

    @Override
    public void deleteDataForDepartment(final DepartmentCode departmentCode) {
        log.info("Deleting data for department {}", departmentCode.getValue());
        final DepartmentId departmentId = departmentServicePort.getDepartmentId(departmentCode);
        final List<UserId> users = this.userRepository.findAllActiveUsersByDepartmentId(departmentId);
        for (final UserId userId : users) {
            log.info("Deleting data for user {}", userId.getValue());
            final OrganizationUser user = this.userRepository.findById(userId);
            user.markAsDeleted();
            this.userRepository.createOrUpdate(user);
        }
    }

    @Override
    public DepartmentCode getDepartmentCode(final DepartmentId departmentId) {
        return departmentServicePort.getDepartmentCode(departmentId);
    }

    @Override
    public void changeFullName(final FullNameChangeCommand fullNameChangeCommand) {
        final OrganizationUser user = this.userRepository.findById(fullNameChangeCommand.getUserId());
        user.changeFullName(fullNameChangeCommand);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserFullNameChangedEvent(user.snapshot()));
    }

    @Override
    public void delete(final UserId userId) {
        final OrganizationUser currentUser = currentUser();
        if (currentUser.getUserId().equals(userId)) {
            throw new UserAccessDeniedException("You cannot delete yourself");
        }
        final OrganizationUser user = userRepository.findById(userId);
        requireManageable(currentUser, user);
        user.markAsDeleted();
        this.userRepository.createOrUpdate(user);
    }

    @Override
    public int anonymizeAll() {
        final List<OrganizationUser> users = this.userRepository.findAll();
        users.forEach(user -> {
            user.anonymize(ERASED_PASSWORD);
            this.userRepository.createOrUpdate(user);
        });
        return users.size();
    }

    @Override
    public void assignMcpKey(final UserId userId, final McpKeyId mcpKeyId) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.assignMcpKey(mcpKeyId);
        this.userRepository.createOrUpdate(user);
    }

    @Override
    public void removeMcpKey(final UserId userId, final McpKeyId mcpKeyId) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.removeMcpKey(mcpKeyId);
        this.userRepository.createOrUpdate(user);
    }

    private OrganizationUser currentUser() {
        return userRepository.findById(authenticationService.currentUserId());
    }

    private void requireManageable(final OrganizationUser currentUser, final OrganizationUser user) {
        if (user == null) {
            throw new UserAccessDeniedException("User cannot be managed by current user");
        }
        if (!currentUser.getUserId().equals(user.getUserId()) && !currentUser.canManage(user)) {
            throw new UserAccessDeniedException("User cannot be managed by current user");
        }
    }
}
