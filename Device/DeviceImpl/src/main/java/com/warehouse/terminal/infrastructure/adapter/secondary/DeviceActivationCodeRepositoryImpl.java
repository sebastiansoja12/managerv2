package com.warehouse.terminal.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.application.port.secondary.DeviceActivationCodeRepository;
import com.warehouse.terminal.domain.model.DeviceActivationCode;
import com.warehouse.terminal.domain.vo.DeviceActivationCodeId;
import com.warehouse.terminal.domain.vo.DeviceActivationCodeState;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.DeviceActivationCodeEntity;

public class DeviceActivationCodeRepositoryImpl implements DeviceActivationCodeRepository {

    private final DeviceActivationCodeReadRepository repository;

    public DeviceActivationCodeRepositoryImpl(final DeviceActivationCodeReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(final DeviceActivationCode activationCode) {
        this.repository.save(toEntity(activationCode));
    }

    @Override
    public Optional<DeviceActivationCode> findByCodeHash(final String codeHash) {
        return this.repository.findByCodeHash(codeHash).map(this::toModel);
    }

    @Override
    public boolean markUsed(final DeviceActivationCodeId activationCodeId, final Instant usedAt) {
        return this.repository.markUsed(activationCodeId.value(), usedAt) > 0;
    }

    @Override
    public void deleteUnusedByDeviceId(final DeviceId deviceId) {
        this.repository.deleteUnusedByDeviceId(deviceId.value());
    }

    @Override
    public void deleteUnusedByUserId(final UserId userId) {
        this.repository.deleteUnusedByUserId(userId.value());
    }

    private DeviceActivationCodeEntity toEntity(final DeviceActivationCode activationCode) {
        return new DeviceActivationCodeEntity(
                activationCode.activationCodeId().value(),
                activationCode.deviceId(),
                activationCode.userId() != null ? activationCode.userId().value() : null,
                activationCode.tenantId() != null ? activationCode.tenantId().value() : null,
                activationCode.departmentCode() != null ? activationCode.departmentCode().value() : null,
                activationCode.codeHash(),
                activationCode.createdAt(),
                activationCode.expiresAt(),
                activationCode.usedAt());
    }

    private DeviceActivationCode toModel(final DeviceActivationCodeEntity entity) {
        return DeviceActivationCode.rehydrate(new DeviceActivationCodeState(
                new DeviceActivationCodeId(entity.getActivationCodeId()),
                entity.getDeviceId(),
                entity.getUserId() != null ? new UserId(entity.getUserId()) : null,
                entity.getTenantId() != null ? TenantId.of(entity.getTenantId()) : null,
                entity.getDepartmentCode() != null ? new DepartmentCode(entity.getDepartmentCode()) : null,
                entity.getCodeHash(),
                entity.getCreatedAt(),
                entity.getExpiresAt(),
                entity.getUsedAt()));
    }
}
