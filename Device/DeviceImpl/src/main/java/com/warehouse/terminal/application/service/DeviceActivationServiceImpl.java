package com.warehouse.terminal.application.service;

import java.time.Duration;
import java.time.Instant;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.application.port.primary.command.DevicePairingCodeCommand;
import com.warehouse.terminal.application.port.primary.result.DeviceActivationCodeIssue;
import com.warehouse.terminal.application.port.secondary.DeviceActivationCodeRepository;
import com.warehouse.terminal.domain.exception.DeviceAccessException;
import com.warehouse.terminal.domain.model.DeviceActivationCode;
import com.warehouse.terminal.domain.model.DeviceActivationCodeFactory;
import com.warehouse.terminal.domain.vo.ActivationCode;

public class DeviceActivationServiceImpl implements DeviceActivationService {

    private final DeviceActivationCodeRepository deviceActivationCodeRepository;

    private final DeviceActivationCodeFactory deviceActivationCodeFactory;

    private final Duration activationCodeValidity;

    public DeviceActivationServiceImpl(final DeviceActivationCodeRepository deviceActivationCodeRepository,
                                       final DeviceActivationCodeFactory deviceActivationCodeFactory,
                                       final Duration activationCodeValidity) {
        this.deviceActivationCodeRepository = deviceActivationCodeRepository;
        this.deviceActivationCodeFactory = deviceActivationCodeFactory;
        this.activationCodeValidity = activationCodeValidity;
    }

    @Override
    public DeviceActivationCodeIssue issue(final DeviceId deviceId) {
        final ActivationCode activationCode = ActivationCode.generate();
        final DeviceActivationCode deviceActivationCode = this.deviceActivationCodeFactory.issueForDevice(deviceId,
                activationCode.hash(), Instant.now(), activationCodeValidity);
        this.deviceActivationCodeRepository.deleteUnusedByDeviceId(deviceId);
        this.deviceActivationCodeRepository.save(deviceActivationCode);
        return new DeviceActivationCodeIssue(activationCode, deviceActivationCode.expiresAt());
    }

    @Override
    public DeviceActivationCodeIssue issueForUser(final DevicePairingCodeCommand command) {
        final ActivationCode activationCode = ActivationCode.generate();
        final DeviceActivationCode deviceActivationCode = this.deviceActivationCodeFactory.issueForUser(
                command.userId(), command.tenantId(), command.departmentCode(), activationCode.hash(), Instant.now(),
                activationCodeValidity);
        this.deviceActivationCodeRepository.deleteUnusedByUserId(command.userId());
        this.deviceActivationCodeRepository.save(deviceActivationCode);
        return new DeviceActivationCodeIssue(activationCode, deviceActivationCode.expiresAt());
    }

    @Override
    public DeviceActivationCode consume(final ActivationCode activationCode) {
        final Instant now = Instant.now();
        return this.deviceActivationCodeRepository.findByCodeHash(activationCode.hash())
                .filter(code -> code.isUsable(now))
                .filter(code -> this.deviceActivationCodeRepository.markUsed(code.activationCodeId(), now))
                .orElseThrow(DeviceAccessException::invalidActivationCode);
    }

    @Override
    public void discardUnused(final DeviceId deviceId) {
        this.deviceActivationCodeRepository.deleteUnusedByDeviceId(deviceId);
    }
}
