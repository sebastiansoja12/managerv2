package com.warehouse.returning.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returning.domain.vo.ReturnAssignee;

public interface UserServicePort {

    Optional<ReturnAssignee> findById(final UserId userId);
}
