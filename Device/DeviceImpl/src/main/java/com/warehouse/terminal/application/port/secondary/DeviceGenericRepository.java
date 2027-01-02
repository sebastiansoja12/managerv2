package com.warehouse.terminal.application.port.secondary;

import java.util.List;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.model.Device;

public interface DeviceGenericRepository {

    Optional<Device> findById(final DeviceId deviceId);

    Optional<Device> findByIdForAuthentication(final DeviceId deviceId);

    Optional<Device> findByExternalSystemId(final String externalSystemId);

    List<Device> findByUserId(final UserId userId);

    void create(final Device device);

    void update(final Device device);

    DeviceId nextDeviceId(final DeviceType type);

    List findAll();
}
