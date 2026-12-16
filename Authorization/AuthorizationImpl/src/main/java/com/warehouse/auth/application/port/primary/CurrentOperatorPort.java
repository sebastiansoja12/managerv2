package com.warehouse.auth.application.port.primary;

import com.warehouse.commonassets.identificator.OperatorId;

public interface CurrentOperatorPort {
    OperatorId getCurrentOperatorId();
}
