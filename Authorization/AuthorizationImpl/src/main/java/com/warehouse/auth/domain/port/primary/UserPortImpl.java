package com.warehouse.auth.domain.port.primary;

import com.warehouse.auth.domain.exception.UserAccessDeniedException;
import com.warehouse.auth.domain.helper.Result;
import com.warehouse.auth.domain.model.FullNameChangeCommand;
import com.warehouse.auth.domain.model.RolePermission;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.model.UpdateUserCommand;
import com.warehouse.auth.domain.service.ApiKeyEncoder;
import com.warehouse.auth.domain.service.AuthenticationService;
import com.warehouse.auth.domain.service.UserService;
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

public class UserPortImpl implements UserPort {

    private static final Logger log = LoggerFactory.getLogger(UserPortImpl.class);

    private static final int API_KEY_SIZE_BYTES = 32;

    private final UserService userService;

    private final AuthenticationService authenticationService;

    private final ApiKeyEncoder apiKeyEncoder;

    private final SecureRandom secureRandom;

    public UserPortImpl(final UserService userService,
                        final AuthenticationService authenticationService,
                        final ApiKeyEncoder apiKeyEncoder) {
        this.userService = userService;
        this.authenticationService = authenticationService;
        this.apiKeyEncoder = apiKeyEncoder;
        this.secureRandom = new SecureRandom();
    }

    @Override
    public OrganizationUser findUser(final String username) {
        return userService.findUser(username);
    }

    @Override
    public OrganizationUser findUserInCurrentDepartment(final String username) {
        final OrganizationUser user = userService.findUser(username);
        if (user != null && !currentUser().canAccessDepartment(user.getDepartmentId())) {
            throw new UserAccessDeniedException("User belongs to another department");
        }
        return user;
    }

    @Override
    public List<OrganizationUser> findAll() {
        return userService.findAll();
    }

    @Override
    public List<OrganizationUser> findAllInCurrentDepartment() {
        final OrganizationUser currentUser = currentUser();
        return userService.findAll()
                .stream()
                .filter(user -> !user.isBusinessCustomer())
                .filter(user -> currentUser.canAccessDepartment(user.getDepartmentId()))
                .toList();
    }

    @Override
    public OrganizationUser findUser(final UserId userId) {
        return userService.findUserById(userId);
    }

    @Override
    public OrganizationUser update(final UpdateUserCommand command) {
        final OrganizationUser currentUser = currentUser();
        requireManageable(currentUser, userService.findUserById(command.userId()));
        final DepartmentId departmentId = userService.getDepartmentId(command.departmentCode());
        if (!currentUser.canAccessDepartment(departmentId)) {
            throw new UserAccessDeniedException("User cannot be moved outside of current user department scope");
        }
        return userService.update(command);
    }

    @Override
    public void changePassword(final UserId userId, final String encodedPassword) {
        this.userService.changePassword(userId, encodedPassword);
        this.authenticationService.revokeSessions(this.userService.findUserById(userId).getUsername());
    }

    @Override
    public void changeLanguage(final UserId userId, final String language) {
        this.userService.changeLanguage(userId, language);
    }

    @Override
    public String revealApiKey(final UserId userId) {
        if (!userId.equals(this.authenticationService.currentUserId())) {
            throw new ProblemDetailsException(ProblemCode.API_KEY_REVEAL_FORBIDDEN, 403,
                    "Only your own API key can be revealed");
        }
        final OrganizationUser user = this.userService.findUserById(userId);
        if (user == null || !user.canAuthenticateWithApiKey()) {
            throw new ProblemDetailsException(ProblemCode.API_KEY_NOT_FOUND, 404, "Active API key was not found");
        }
        return this.userService.findApiKeySecret(userId).orElseThrow(() -> new ProblemDetailsException(ProblemCode.API_KEY_NOT_REVEALABLE, 409,
                "This API key was stored as a hash only. Generate a new key to enable revealing it."));
    }

    @Override
    public String regenerateApiKey(final UserId userId) {
        final String apiKey = generateApiKey();
        this.userService.issueApiKey(userId, this.apiKeyEncoder.encode(userId, apiKey).key(), apiKey, Instant.now());
        return apiKey;
    }

    @Override
    public String regenerateBusinessCustomerApiKey(final UserId userId) {
        final OrganizationUser user = userService.findUserById(userId);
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
        this.userService.changeApiKey(userId, null);
    }

    private String generateApiKey() {
        final byte[] randomBytes = new byte[API_KEY_SIZE_BYTES];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    @Override
    public void changeRole(final UserId userId, final OrganizationUser.Role role) {
        final OrganizationUser currentUser = currentUser();
        requireManageable(currentUser, userService.findUserById(userId));
        if (!currentUser.canAssignRole(role)) {
            throw new UserAccessDeniedException("Role " + role + " cannot be assigned by current user");
        }
        this.userService.changeRole(userId, role);
    }

    @Override
    public void changeAdminDepartmentInfo(final UserDepartmentUpdateRequest request) {
        this.userService.updateDefaultDepartmentUser(request);
    }

    @Override
    public Result<Void, String> addPermission(final UserId userIdToModify, final String permission) {

        final UserId currentlyLoggedUser = authenticationService.currentUserId();

        if (userIdToModify.equals(currentlyLoggedUser)) {
            return Result.failure("You cannot add permission to yourself");
        }

        final RolePermission rolePermission = new RolePermission(UserPermission.valueOf(permission));

        final OrganizationUser user = this.userService.findUserById(userIdToModify);
        requireManageable(currentUser(), user);

        if (rolePermission.isAdmin()) {
            if (user != null && !user.isAdmin()) {
                return Result.failure("UserPermission " + permission + " cannot be assigned to nonadmin user");
            }
        }

        this.userService.addPermission(userIdToModify, permission);

        return Result.success();
    }

    @Override
    public Result<Void, String> removePermission(final UserId userIdToModify, final String permission) {

        final UserId currentlyLoggedUser = authenticationService.currentUserId();

        if (userIdToModify.equals(currentlyLoggedUser)) {
            return Result.failure("You cannot remove permission for yourself");
        }

        requireManageable(currentUser(), this.userService.findUserById(userIdToModify));

        this.userService.removePermission(userIdToModify, permission);

        return Result.success();
    }

    @Override
    public void deleteDataForDepartment(final DepartmentCode departmentCode) {
        log.info("Deleting data for department {}", departmentCode.getValue());
        final List<UserId> users = this.userService.findAllActiveUsersByDepartmentCode(departmentCode);
        for (final UserId user : users) {
            log.info("Deleting data for user {}", user.getValue());
            this.userService.deleteDataForUser(user);
        }
    }

    @Override
    public DepartmentCode getDepartmentCode(final DepartmentId departmentId) {
        return userService.getDepartmentCode(departmentId);
    }

    @Override
    public void changeFullName(final FullNameChangeCommand fullNameChangeCommand) {
        this.userService.changeFullName(fullNameChangeCommand);
    }

    @Override
    public void delete(final UserId userId) {
        final OrganizationUser currentUser = currentUser();
        if (currentUser.getUserId().equals(userId)) {
            throw new UserAccessDeniedException("You cannot delete yourself");
        }
        requireManageable(currentUser, userService.findUserById(userId));
        this.userService.deleteDataForUser(userId);
    }

    private OrganizationUser currentUser() {
        return userService.findUserById(authenticationService.currentUserId());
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
