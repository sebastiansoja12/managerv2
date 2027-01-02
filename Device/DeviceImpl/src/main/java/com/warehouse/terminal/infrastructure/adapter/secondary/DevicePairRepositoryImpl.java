package com.warehouse.terminal.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.application.port.secondary.DevicePairRepository;
import com.warehouse.terminal.domain.model.DevicePair;
import com.warehouse.terminal.domain.model.device.Terminal;
import com.warehouse.terminal.domain.vo.DevicePairId;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.DevicePairEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.mapper.EntityToModelMapper;

public class DevicePairRepositoryImpl implements DevicePairRepository {

    private final DevicePairReadRepository repository;

    private final EntityToModelMapper toModelMapper;

    public DevicePairRepositoryImpl(final DevicePairReadRepository repository,
                                    final EntityToModelMapper toModelMapper) {
        this.repository = repository;
        this.toModelMapper = toModelMapper;
    }

    @Override
    public void pair(final DevicePair devicePair) {
        final DevicePairEntity devicePairEntity = DevicePairEntity.from(devicePair);
        this.repository.save(devicePairEntity);
    }

    @Override
    public void unpair(final Terminal terminal, final DevicePairId devicePairId) {
        final DevicePairEntity devicePairEntity = new DevicePairEntity(
                devicePairId,
                terminal.deviceId(),
                false,
                Instant.now(),
                StringUtils.EMPTY,
                null,
                null);
        this.repository.save(devicePairEntity);
    }

    @Override
    public DevicePair findDevicePairByDeviceId(final DeviceId deviceId) {
        final Optional<DevicePairEntity> devicePairEntity = this.repository.findByDeviceId(deviceId);
        return devicePairEntity.map(this.toModelMapper::map).orElse(DevicePair.notPaired());
    }

    @Override
    public void update(final DevicePair devicePair) {
        final DevicePairEntity deviceEntity = DevicePairEntity.from(devicePair);
        this.repository.save(deviceEntity);
    }

    @Override
    public Optional<DevicePair> findByDeviceId(final DeviceId deviceId) {
        final Optional<DevicePairEntity> devicePairEntity = this.repository.findByDeviceId(deviceId);
        return devicePairEntity.map(this.toModelMapper::map);
    }

    @Override
    public Optional<DevicePair> findByPairKey(final String pairKey) {
        return this.repository.findByPairKey(pairKey).map(this.toModelMapper::map);
    }

    @Override
    public void save(final DevicePair devicePair) {
        final DevicePairEntity devicePairEntity = DevicePairEntity.from(devicePair);
        this.repository.save(devicePairEntity);
    }
}
