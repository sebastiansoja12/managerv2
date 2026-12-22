package com.warehouse.auth.domain.vo;

import java.time.Instant;
import java.util.Set;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.model.RolePermission;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.McpKeyId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

public record OrganizationUserState(UserId userId,
                                    OperatorId operatorId,
                                    String username,
                                    String password,
                                    String firstName,
                                    String lastName,
                                    String email,
                                    OrganizationUser.Role role,
                                    DepartmentId departmentId,
                                    String language,
                                    String apiKey,
                                    Instant apiKeyIssuedAt,
                                    McpKeyId mcpKeyId,
                                    Set<RolePermission> permissions,
                                    Boolean deleted,
                                    Boolean initial,
                                    Instant createdAt,
                                    Instant updatedAt) {
}
