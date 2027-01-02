package com.warehouse.terminal.infrastructure.adapter.secondary;

import java.util.Optional;
import java.util.UUID;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.application.port.secondary.DeviceSettingsRepository;
import com.warehouse.terminal.domain.model.DeviceSettings;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.DeviceSettingsEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.mapper.EntityToModelMapper;

public class DeviceSettingsRepositoryImpl implements DeviceSettingsRepository {

    private final DeviceSettingsReadRepository repository;

    private final EntityToModelMapper toModelMapper;

    public DeviceSettingsRepositoryImpl(final DeviceSettingsReadRepository repository,
                                        final EntityToModelMapper toModelMapper) {
        this.repository = repository;
        this.toModelMapper = toModelMapper;
    }

    @Override
    public DeviceSettings getDeviceSettings(final DeviceId deviceId) {
        final Optional<DeviceSettingsEntity> deviceSettingsEntity = repository.findByDeviceId(deviceId);
        return deviceSettingsEntity.map(this.toModelMapper::map).orElse(DeviceSettings.empty());
    }

    @Override
    public void saveOrUpdate(final DeviceSettings deviceSettings) {
        final String deviceSettingsId = this.repository.findByDeviceId(deviceSettings.deviceId())
                .map(DeviceSettingsEntity::getDeviceSettingsId)
                .orElseGet(this::deviceSettingsId);
        this.repository.save(DeviceSettingsEntity.from(deviceSettings, deviceSettingsId));
    }

    private String deviceSettingsId() {
        return UUID.randomUUID().toString();
    }
}
