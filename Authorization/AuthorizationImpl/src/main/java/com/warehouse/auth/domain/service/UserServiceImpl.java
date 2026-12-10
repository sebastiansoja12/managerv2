package com.warehouse.auth.domain.service;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.auth.domain.event.*;
import com.warehouse.auth.domain.exception.AuthenticationErrorException;
import com.warehouse.auth.domain.model.FullNameChangeCommand;
import com.warehouse.auth.domain.model.UpdateUserCommand;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.port.secondary.DepartmentServicePort;
import com.warehouse.auth.domain.port.secondary.UserRepository;
import com.warehouse.auth.domain.port.secondary.UserEventPublisher;
import com.warehouse.auth.domain.vo.RegisterResponse;
import com.warehouse.auth.domain.vo.UserDepartmentUpdateRequest;
import com.warehouse.auth.domain.vo.UserResponse;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.McpKeyId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final String ERASED_PASSWORD = "{erased}";


    private final UserRepository userRepository;

    private final DepartmentServicePort departmentServicePort;

    private final RolePermissionService rolePermissionService;

    private final UserEventPublisher userEventPublisher;

    public UserServiceImpl(final UserRepository userRepository,
                           final DepartmentServicePort departmentServicePort,
                           final RolePermissionService rolePermissionService,
                           final UserEventPublisher userEventPublisher) {
        this.userRepository = userRepository;
        this.departmentServicePort = departmentServicePort;
        this.rolePermissionService = rolePermissionService;
        this.userEventPublisher = userEventPublisher;
    }

    @Override
    public RegisterResponse create(final OrganizationUser user) {
        userRepository.createOrUpdate(user);
        final DepartmentCode departmentCode = departmentServicePort.getDepartmentCode(user.getDepartmentId());
        final UserResponse userResponse = UserResponse.from(user, departmentCode);
        this.userEventPublisher.publish(new UserCreatedEvent(user.snapshot()));
        return new RegisterResponse(userResponse);
    }

    @Override
    public OrganizationUser findUser(final String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public List<OrganizationUser> findAll() {
        return userRepository.findAll();
    }

    @Override
    public OrganizationUser update(final UpdateUserCommand command) {
        final OrganizationUser user = userRepository.findById(command.userId());
        if (user == null) {
            throw new AuthenticationErrorException("User does not exist");
        }
        final DepartmentId departmentId = departmentServicePort.getDepartmentId(command.departmentCode());
        user.update(command, departmentId);
        userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
        return user;
    }

    @Override
    public UserId nextUserId() {
        return new UserId((System.currentTimeMillis() % 900000) + 100000);
    }

    @Override
    public void changeFullName(final FullNameChangeCommand request) {
        final OrganizationUser user = this.userRepository.findById(request.getUserId());
        user.changeFullName(request);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserFullNameChangedEvent(user.snapshot()));
    }

    @Override
    public void changePassword(final UserId userId, final String encodedPassword) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.changePassword(encodedPassword);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
    }

    @Override
    public void changeLanguage(final UserId userId, final String language) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.changeLanguage(language);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
    }

    @Override
    public Optional<String> findApiKeySecret(final UserId userId) {
        return this.userRepository.findApiKeySecret(userId);
    }

    @Override
    public void changeApiKey(final UserId userId, final String apiKey) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.changeApiKey(apiKey);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
    }

    @Override
    public void issueApiKey(final UserId userId, final String apiKeyHash, final String secret, final Instant issuedAt) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.issueApiKey(apiKeyHash, issuedAt);
        this.userRepository.saveApiKey(user, secret);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
    }

    @Override
    public Optional<OrganizationUser> findByApiKeyHash(final String apiKeyHash) {
        return this.userRepository.findByApiKeyHash(apiKeyHash);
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

    @Override
    public Optional<OrganizationUser> findByIdInOperator(final UserId userId, final OperatorId operatorId) {
        return this.userRepository.findByIdInOperator(userId, operatorId);
    }

    @Override
    public void changeRole(final UserId userId, final OrganizationUser.Role role) {
        final OrganizationUser user = this.userRepository.findById(userId)
                .changeRole(role, this.rolePermissionService.findForRole(role));
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
        this.userEventPublisher.publish(new UserRoleChangedEvent(user.snapshot()));
    }

    @Override
    public void addPermission(final UserId userId, final String permission) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.addPermission(this.rolePermissionService.findByName(permission));
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserRoleAddedEvent(user.snapshot()));
    }

    @Override
    public void removePermission(final UserId userId, final String permission) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.removePermission(this.rolePermissionService.findByName(permission));
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserRoleRemovedEvent(user.snapshot()));
    }

    @Override
    public OrganizationUser findUserById(final UserId userId) {
        return this.userRepository.findById(userId);
    }

    @Override
    public OrganizationUser findByEmail(final String email) {
        return this.userRepository.findByEmail(email);
    }

    @Override
    public List<UserId> findAllActiveUsersByDepartmentCode(final DepartmentCode departmentCode) {
        final DepartmentId departmentId = departmentServicePort.getDepartmentId(departmentCode);
        return this.userRepository.findAllActiveUsersByDepartmentId(departmentId);
    }

    @Override
    public void deleteDataForUser(final UserId userId) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.markAsDeleted();
        this.userRepository.createOrUpdate(user);
    }

    @Override
    public void updateDefaultDepartmentUser(final UserDepartmentUpdateRequest request) {
        final OrganizationUser user = this.userRepository.findById(request.userId());
        user.updateUserInfo(request);
        this.userRepository.createOrUpdate(user);
        this.userEventPublisher.publish(new UserChangedEvent(user.snapshot()));
    }

    @Override
    public UserId findInitialUser() {
        return this.userRepository.findInitialUser();
    }

    @Override
    public DepartmentCode getDepartmentCode(final DepartmentId departmentId) {
        return departmentServicePort.getDepartmentCode(departmentId);
    }

    @Override
    public DepartmentId getDepartmentId(final DepartmentCode departmentCode) {
        return departmentServicePort.getDepartmentId(departmentCode);
    }

    @Override
    public void anonymize(final UserId userId) {
        final OrganizationUser user = this.userRepository.findById(userId);
        user.anonymize(ERASED_PASSWORD);
        this.userRepository.createOrUpdate(user);
    }
}
