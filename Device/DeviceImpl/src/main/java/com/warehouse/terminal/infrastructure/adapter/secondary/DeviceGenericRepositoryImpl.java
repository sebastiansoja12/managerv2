package com.warehouse.terminal.infrastructure.adapter.secondary;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.application.port.secondary.DeviceGenericRepository;
import com.warehouse.terminal.application.port.secondary.DeviceRepository;
import com.warehouse.terminal.domain.model.Device;

@Repository
public class DeviceGenericRepositoryImpl implements DeviceGenericRepository {

    private final Set<DeviceRepository> repositories;

    public DeviceGenericRepositoryImpl(final Set<DeviceRepository> repositories) {
        this.repositories = repositories;
    }

    @Override
    public Optional<Device> findById(final DeviceId deviceId) {
        final DeviceRepository repository = determineDeviceRepository(deviceId.type());
        return Optional.ofNullable(repository.findById(deviceId));
    }

    @Override
    public Optional<Device> findByIdForAuthentication(final DeviceId deviceId) {
        final DeviceRepository repository = determineDeviceRepository(deviceId.type());
        return repository.findByIdForAuthentication(deviceId);
    }

    @Override
    public Optional<Device> findByExternalSystemId(final String externalSystemId) {
        for (final DeviceRepository repository : repositories) {
            final Optional<Device> device = repository.findByExternalSystemId(externalSystemId);
            if (device.isPresent()) {
                return device;
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Device> findByUserId(final UserId userId) {
        return repositories.stream()
                .flatMap(repository -> repository.findByUserId(userId).stream())
                .toList();
    }

    @Override
    public void create(final Device device) {
        final DeviceRepository repository = determineDeviceRepository(device.deviceType());
        repository.saveOrUpdate(device);
    }

    @Override
    public void update(final Device device) {
        final DeviceRepository repository = determineDeviceRepository(device.deviceType());
        repository.saveOrUpdate(device);
    }

    @Override
    public DeviceId nextDeviceId(final DeviceType type) {
        final DeviceRepository repository = determineDeviceRepository(type);
        return repository.nextDeviceId();
    }

    @Override
    public List findAll() {
        return repositories.stream()
                .flatMap(repository -> repository.findAll().stream())
                .toList();
    }

    private DeviceRepository determineDeviceRepository(final DeviceType type) {
        return repositories.stream()
                .filter(repository -> repository.canHandle(type))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No repository found for device type: " + type));
    }

}
