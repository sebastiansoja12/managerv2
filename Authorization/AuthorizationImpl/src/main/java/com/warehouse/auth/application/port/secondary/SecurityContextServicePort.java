package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

public interface SecurityContextServicePort {

    UserId currentUserId();

    OperatorId currentOperatorId();

    void clear();
}
