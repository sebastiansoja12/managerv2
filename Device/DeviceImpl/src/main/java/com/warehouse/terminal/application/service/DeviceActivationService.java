package com.warehouse.terminal.application.service;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.application.port.primary.command.DevicePairingCodeCommand;
import com.warehouse.terminal.application.port.primary.result.DeviceActivationCodeIssue;
import com.warehouse.terminal.domain.model.DeviceActivationCode;
import com.warehouse.terminal.domain.vo.ActivationCode;

public interface DeviceActivationService {
    DeviceActivationCodeIssue issue(final DeviceId deviceId);
    DeviceActivationCodeIssue issueForUser(final DevicePairingCodeCommand command);
    DeviceActivationCode consume(final ActivationCode activationCode);
    void discardUnused(final DeviceId deviceId);
}
