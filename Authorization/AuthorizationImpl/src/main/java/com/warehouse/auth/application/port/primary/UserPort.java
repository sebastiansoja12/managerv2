package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.domain.helper.Result;
import com.warehouse.auth.domain.vo.FullNameChangeCommand;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.vo.UpdateUserCommand;
import com.warehouse.auth.domain.vo.UserDepartmentUpdateRequest;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.McpKeyId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

import java.util.List;
import java.util.Optional;


public interface UserPort {

    List<OrganizationUser> findAll();

    List<OrganizationUser> findAllInCurrentDepartment();

    OrganizationUser findUser(String username);

    OrganizationUser findUserInCurrentDepartment(final String username);

    OrganizationUser findUser(UserId userId);

    Optional<OrganizationUser> findUserInOperator(final UserId userId, final OperatorId operatorId);

    Optional<OrganizationUser> findByApiKeyHash(final String apiKeyHash);

    UserId findInitialUser();

    OrganizationUser update(final UpdateUserCommand command);

    void changePassword(final UserId userId, final String encodedPassword);

    void changeLanguage(final UserId userId, final String language);

    String revealApiKey(final UserId userId);

    String regenerateApiKey(final UserId userId);

    String regenerateBusinessCustomerApiKey(final UserId userId);

    void deleteApiKey(final UserId userId);

    void changeRole(final UserId userId, final OrganizationUser.Role role);

    void changeAdminDepartmentInfo(final UserDepartmentUpdateRequest request);

    Result<Void, String> addPermission(final UserId userId, final String permission);

    Result<Void, String> removePermission(final UserId userId, final String permission);

    void deleteDataForDepartment(final DepartmentCode departmentCode);

    DepartmentCode getDepartmentCode(final DepartmentId departmentId);

    void changeFullName(final FullNameChangeCommand fullNameChangeCommand);

    void delete(final UserId userId);

    int anonymizeAll();

    void assignMcpKey(final UserId userId, final McpKeyId mcpKeyId);

    void removeMcpKey(final UserId userId, final McpKeyId mcpKeyId);
}
