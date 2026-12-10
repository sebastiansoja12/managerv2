package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

public record ReturnTokenLookupCommand(ReturnTokenCode code, DepartmentId departmentId, OperatorId operatorId,
                                       UserId userId, DeviceId deviceId) {

    @Override
    public String toString() {
        return "ReturnTokenLookupCommand[code=******, departmentId=" + departmentId + ", operatorId=" + operatorId
                + ", userId=" + userId + ", deviceId=" + deviceId + "]";
    }
}
