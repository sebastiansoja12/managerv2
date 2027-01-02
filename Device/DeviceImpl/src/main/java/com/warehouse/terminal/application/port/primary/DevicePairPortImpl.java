package com.warehouse.terminal.application.port.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.application.port.primary.command.DeviceActivationCommand;
import com.warehouse.terminal.application.port.primary.command.DeviceHeartbeatCommand;
import com.warehouse.terminal.application.port.primary.command.DeviceOperatorSessionCommand;
import com.warehouse.terminal.application.port.primary.command.DevicePairingCodeCommand;
import com.warehouse.terminal.application.port.primary.result.DeviceActivationCodeIssue;
import com.warehouse.terminal.application.port.primary.result.DeviceActivationResult;
import com.warehouse.terminal.application.port.primary.result.DeviceHeartbeatResult;
import com.warehouse.terminal.application.port.primary.result.DeviceOperatorSessionResult;
import com.warehouse.terminal.application.service.*;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.exception.DeviceAccessException;
import com.warehouse.terminal.domain.model.*;
import com.warehouse.terminal.domain.model.device.DeviceFactory;
import com.warehouse.terminal.domain.model.device.Terminal;
import com.warehouse.terminal.domain.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;

public class DevicePairPortImpl implements DevicePairPort {

    private static final Logger log = LoggerFactory.getLogger(DevicePairPortImpl.class);

    private static final String INSTALLATION_ID_PREFIX = "app:";

    private final DeviceGenericService deviceGenericService;

    private final UserService userService;

    private final DevicePairService devicePairService;

    private final DeviceVersionService deviceVersionService;

    private final DevicePairValidationService devicePairValidationService;

    private final DeviceActivationService deviceActivationService;

    private final TenantContext tenantContext;

    private final DeviceFactory deviceFactory;

    public DevicePairPortImpl(final DeviceGenericService deviceGenericService,
                              final UserService userService,
                              final DevicePairService devicePairService,
                              final DeviceVersionService deviceVersionService,
                              final DevicePairValidationService devicePairValidationService,
                              final DeviceActivationService deviceActivationService,
                              final TenantContext tenantContext,
                              final DeviceFactory deviceFactory) {
        this.deviceGenericService = deviceGenericService;
        this.userService = userService;
        this.devicePairService = devicePairService;
        this.deviceVersionService = deviceVersionService;
        this.devicePairValidationService = devicePairValidationService;
        this.deviceActivationService = deviceActivationService;
        this.tenantContext = tenantContext;
        this.deviceFactory = deviceFactory;
    }

    @Override
    public boolean isPaired(final DeviceId deviceId) {
        final DevicePair devicePair = this.devicePairService.findByDeviceId(deviceId);
        return devicePair != null && devicePair.isPaired();
    }

    @Override
    public boolean isValid(final DeviceId deviceId) {
        final Device device = this.deviceGenericService.findByDeviceId(deviceId);
        final DeviceVersion deviceVersion = this.deviceVersionService.findByDeviceId(deviceId);
        final DevicePair devicePair = this.devicePairService.findByDeviceId(deviceId);
        return device != null && deviceVersion != null && devicePair != null;
    }

    @Override
    public boolean isPairKeyValid(final String pairKey) {
        if (StringUtils.isBlank(pairKey)) {
            return false;
        }
        return this.devicePairService.findValidByPairKey(pairKey)
                .map(DevicePair::deviceId)
                .map(deviceId -> {
                    try {
                        return this.deviceGenericService.findByDeviceId(deviceId);
                    } catch (final RuntimeException ex) {
                        return null;
                    }
                })
                .map(device -> DeviceStatus.ACTIVE.equals(device.status()))
                .orElse(false);
    }

    @Override
    public boolean isUserValid(final DeviceId deviceId, final Username username) {
        final Device device = this.deviceGenericService.findByDeviceId(deviceId);
        if (device == null) {
            return false;
        }
        return this.userService.existsByUsername(username);
    }

    @Override
    public boolean isVersionValid(final DeviceId deviceId, final DeviceVersion deviceVersion) {
        final Device device = this.deviceGenericService.findByDeviceId(deviceId);
        if (device == null || deviceVersion == null) {
            return false;
        }
        if (device instanceof Terminal terminal) {
            return terminal.version() != null && terminal.version().equals(deviceVersion.version());
        }
        return false;
    }

    @Override
    public boolean updateRequired(final DeviceId deviceId, final DeviceVersion version) {
        final DeviceVersion deviceVersion = this.deviceVersionService.findByDeviceId(deviceId);
        return deviceVersion != null && !deviceVersion.version().equals(version.version());
    }

    @Override
    public void unpair(final Terminal terminal) {
        this.devicePairService.unpairDevice(terminal.terminalId());
    }

    @Transactional
    @Override
    public DeviceActivationCodeIssue issueActivationCode(final DeviceId deviceId) {
        final Device device = this.deviceGenericService.findByDeviceId(deviceId);
        if (!DeviceStatus.ACTIVE.equals(device.status())) {
            throw DeviceAccessException.deviceNotActive();
        }
        final DeviceActivationCodeIssue issue = this.deviceActivationService.issue(deviceId);
        log.info("Issued activation code for device [{}]", deviceId.getValue());
        return issue;
    }

    @Transactional
    @Override
    public DeviceActivationResult activate(final DeviceActivationCommand command) {
        final DeviceActivationCode activationCode = this.deviceActivationService.consume(command.activationCode());
        final Device device = activationCode.isUserPairing()
                ? pairUserDevice(activationCode, command)
                : this.deviceGenericService.findByDeviceIdForAuthentication(activationCode.deviceId())
                        .filter(candidate -> DeviceStatus.ACTIVE.equals(candidate.status()))
                        .orElseThrow(DeviceAccessException::deviceNotActive);
        final IssuedDevicePairKey pairKey = this.devicePairService.activateDevice(device);
        log.info("Activated device [{}]", device.deviceId().getValue());
        return new DeviceActivationResult(device, pairKey.pairKey(), pairKey.expiresAt());
    }

    @Transactional
    @Override
    public DeviceActivationCodeIssue issuePairingCode(final DevicePairingCodeCommand command) {
        final DeviceActivationCodeIssue issue = this.deviceActivationService.issueForUser(command);
        log.info("Issued device pairing code for user [{}]", command.userId().value());
        return issue;
    }

    private Device pairUserDevice(final DeviceActivationCode activationCode, final DeviceActivationCommand command) {
        if (StringUtils.isBlank(command.installationId())) {
            throw DeviceAccessException.missingInstallationId();
        }
        final String externalSystemId = INSTALLATION_ID_PREFIX + command.installationId().trim();
        return this.tenantContext.runAs(activationCode.tenantId(), activationCode.userId(),
                () -> this.deviceGenericService.findByExternalSystemId(externalSystemId)
                        .map(device -> assignToUser(device, activationCode.userId()))
                        .orElseGet(() -> createUserDevice(externalSystemId, activationCode, command)));
    }

    private Device assignToUser(final Device device, final UserId userId) {
        if (!DeviceStatus.ACTIVE.equals(device.status())) {
            throw DeviceAccessException.deviceNotActive();
        }
        final boolean shared = device.ownership() != null && device.ownership().isShared();
        if (!shared && !userId.equals(device.userId())) {
            this.deviceGenericService.assignUser(device.deviceId(), userId);
            device.assignUser(userId);
            log.info("Assigned device [{}] to user [{}]", device.deviceId().getValue(), userId.value());
        }
        return device;
    }

    private Device createUserDevice(final String externalSystemId,
                                    final DeviceActivationCode activationCode,
                                    final DeviceActivationCommand command) {
        final DeviceType deviceType = command.deviceType() != null ? command.deviceType() : DeviceType.MOBILE;
        final DeviceId deviceId = this.deviceGenericService.nextDeviceId(deviceType);
        final DeviceIdentity identity = DeviceIdentity.ofExternalSystem(externalSystemId);
        final DeviceHardware hardware = DeviceHardware.of(StringUtils.trimToNull(command.manufacturer()),
                StringUtils.trimToNull(command.model()));
        final DeviceSoftware software = DeviceSoftware.of(StringUtils.trimToNull(command.osName()),
                StringUtils.trimToNull(command.osVersion()), StringUtils.trimToNull(command.appVersion()));
        final OwnershipProfile ownership = OwnershipProfile.initializeOwnership("", activationCode.userId(),
                activationCode.departmentCode(), null, activationCode.tenantId());
        final Device device = this.deviceFactory.create(deviceId, deviceType, identity, hardware, software,
                DeviceNetwork.empty(), DeviceLocation.empty(), ownership, null, null);
        this.deviceGenericService.create(device);
        log.info("Created device [{}] while pairing with user [{}]", deviceId.getValue(),
                activationCode.userId().value());
        return device;
    }

    @Transactional
    @Override
    public void revoke(final DeviceId deviceId) {
        this.deviceGenericService.findByDeviceId(deviceId);
        this.deviceActivationService.discardUnused(deviceId);
        if (this.devicePairService.revokePairing(deviceId)) {
            log.info("Revoked pairing of device [{}]", deviceId.getValue());
        }
    }

    @Override
    public DeviceOperatorSessionResult startOperatorSession(final DeviceOperatorSessionCommand command) {
        final DevicePair devicePair = findValidPair(command.pairKey());
        final Device device = this.deviceGenericService.findByDeviceId(devicePair.deviceId());
        this.devicePairValidationService.validateOperator(device, command.userId());
        final DevicePair session = this.devicePairService.startOperatorSession(devicePair, command.userId());
        log.info("Started operator session on device [{}]", devicePair.deviceId().getValue());
        return new DeviceOperatorSessionResult(device, session.operatorSessionExpiresAt());
    }

    @Override
    public void endOperatorSession(final DeviceOperatorSessionCommand command) {
        final DevicePair devicePair = findValidPair(command.pairKey());
        this.devicePairService.endOperatorSession(devicePair, command.userId());
    }

    @Override
    public DeviceHeartbeatResult heartbeat(final DeviceHeartbeatCommand command) {
        final DevicePair devicePair = findValidPair(command.pairKey());
        final DeviceId deviceId = devicePair.deviceId();
        final Device device = this.deviceGenericService.findByDeviceId(deviceId);
        if (StringUtils.isNotBlank(command.version()) && !command.version().equals(device.version())) {
            this.deviceGenericService.updateVersionField(deviceId, command.version());
        }
        reportHardware(device, command);
        reportSoftware(device, command);
        this.devicePairService.recordHeartbeat(devicePair);
        final boolean updateRequired = StringUtils.isNotBlank(command.version())
                && updateRequired(deviceId, new DeviceVersion(command.version(), deviceId));
        final Instant operatorSessionExpiresAt = devicePair.activeOperator(Instant.now())
                .map(operator -> devicePair.operatorSessionExpiresAt())
                .orElse(null);
        return new DeviceHeartbeatResult(updateRequired, operatorSessionExpiresAt);
    }

    private void reportHardware(final Device device, final DeviceHeartbeatCommand command) {
        final String manufacturer = StringUtils.trimToNull(command.manufacturer());
        final String model = StringUtils.trimToNull(command.model());
        final DeviceHardware current = device.hardware();
        if ((manufacturer == null && model == null) || (current != null
                && Objects.equals(manufacturer, current.manufacturer()) && Objects.equals(model, current.model()))) {
            return;
        }
        this.deviceGenericService.updateHardware(device.deviceId(), DeviceHardware.of(manufacturer, model));
    }

    private void reportSoftware(final Device device, final DeviceHeartbeatCommand command) {
        if (DeviceType.SCANNER.equals(device.deviceType())
                || StringUtils.isAllBlank(command.osName(), command.osVersion())) {
            return;
        }
        final String osName = StringUtils.trimToNull(command.osName());
        final String osVersion = StringUtils.trimToNull(command.osVersion());
        final String appVersion = StringUtils.isNotBlank(command.version()) ? command.version() : device.version();
        final DeviceSoftware current = device.software();
        if (current != null && Objects.equals(osName, current.osName())
                && Objects.equals(osVersion, current.osVersion())
                && Objects.equals(appVersion, current.appVersion())) {
            return;
        }
        this.deviceGenericService.updateSoftware(device.deviceId(), DeviceSoftware.of(osName, osVersion, appVersion));
    }

    private DevicePair findValidPair(final DevicePairKey pairKey) {
        if (pairKey == null || StringUtils.isBlank(pairKey.value())) {
            throw DeviceAccessException.invalidCredentials();
        }
        return this.devicePairService.findValidByPairKey(pairKey.value())
                .orElseThrow(DeviceAccessException::invalidCredentials);
    }
}
