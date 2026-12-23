package com.warehouse.chat.domain.vo;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record ChatParticipant(UserId userId,
                              String username,
                              String firstName,
                              String lastName,
                              DepartmentCode departmentCode,
                              String role,
                              TenantId operatorId) {
}
