package com.warehouse.terminal.application.port.primary;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.application.port.primary.command.DeviceActivationCommand;
import com.warehouse.terminal.application.port.primary.command.DeviceHeartbeatCommand;
import com.warehouse.terminal.application.port.primary.command.DevicePairingCodeCommand;
import com.warehouse.terminal.application.port.primary.command.DeviceOperatorSessionCommand;
import com.warehouse.terminal.application.port.primary.result.DeviceActivationCodeIssue;
import com.warehouse.terminal.application.port.primary.result.DeviceActivationResult;
import com.warehouse.terminal.application.port.primary.result.DeviceHeartbeatResult;
import com.warehouse.terminal.application.port.primary.result.DeviceOperatorSessionResult;
import com.warehouse.terminal.domain.model.DeviceVersion;
import com.warehouse.terminal.domain.model.device.Terminal;

public interface DevicePairPort {
    boolean isPaired(final DeviceId deviceId);
    boolean isValid(final DeviceId deviceId);
    boolean isPairKeyValid(final String pairKey);
    boolean isUserValid(final DeviceId deviceId, final Username username);
    boolean isVersionValid(final DeviceId deviceId, final DeviceVersion version);
    boolean updateRequired(final DeviceId deviceId, final DeviceVersion version);

    void unpair(final Terminal terminal);

    DeviceActivationCodeIssue issueActivationCode(final DeviceId deviceId);
    DeviceActivationResult activate(final DeviceActivationCommand command);
    DeviceActivationCodeIssue issuePairingCode(final DevicePairingCodeCommand command);
    void revoke(final DeviceId deviceId);

    DeviceOperatorSessionResult startOperatorSession(final DeviceOperatorSessionCommand command);
    void endOperatorSession(final DeviceOperatorSessionCommand command);
    DeviceHeartbeatResult heartbeat(final DeviceHeartbeatCommand command);
}
