package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

public record ReturnTokenLookupCommand(ReturnTokenCode code, DepartmentId departmentId, TenantId tenantId,
                                       UserId userId, DeviceId deviceId) {

    @Override
    public String toString() {
        return "ReturnTokenLookupCommand[code=******, departmentId=" + departmentId + ", tenantId=" + tenantId
                + ", userId=" + userId + ", deviceId=" + deviceId + "]";
    }
}
