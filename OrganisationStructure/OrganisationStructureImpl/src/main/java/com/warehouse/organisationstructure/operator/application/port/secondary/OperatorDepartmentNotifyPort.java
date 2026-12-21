package com.warehouse.organisationstructure.operator.application.port.secondary;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;

public interface OperatorDepartmentNotifyPort {
    void notifyOperatorCreated(final OperatorSnapshot snapshot, final UserId adminUserId);
}
