package com.warehouse.terminal.application.service;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.domain.model.Device;

public interface DevicePairValidationService {
    void validateOperator(final Device device, final UserId userId);
    boolean userExists(final Username username);
}
