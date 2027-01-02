package com.warehouse.terminal.domain.model;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.vo.*;

public interface Device {

    DeviceId deviceId();

    ExternalId<String> externalDeviceId();

    DeviceType deviceType();

    DeviceStatus status();

    DeviceIdentity identity();

    DeviceHardware hardware();

    DeviceSoftware software();

    DeviceNetwork network();

    SecurityProfile security();

    DeviceLocation location();

    OwnershipProfile ownership();

    Instant createdAt();

    Instant updatedAt();

    DeviceSnapshot toSnapshot();

    UserId userId();

    DepartmentCode departmentCode();

    default TenantId tenantId() {
        return Optional.ofNullable(ownership()).map(OwnershipProfile::tenantId).orElse(null);
    }

    default boolean isShared() {
        return Optional.ofNullable(ownership()).map(OwnershipProfile::isShared).orElse(false);
    }

    String version();

    Instant lastUpdate();

    default Boolean isActive() {
        return DeviceStatus.ACTIVE.equals(status());
    }

    void assignUser(UserId userId);

    void assignDepartmentCode(final DepartmentCode departmentCode);

    default void updateVersion(final String version) {
        throw new UnsupportedOperationException();
    }

    void updateStatus(final DeviceStatus status);

    void updateActive(final Boolean active);

    void updateIdentity(final DeviceIdentity identity);

    void updateHardware(final DeviceHardware hardware);

    default void updateSoftware(final DeviceSoftware software) {
        throw new UnsupportedOperationException();
    }

    void updateNetwork(final DeviceNetwork network);

    default void updateSecurity(final SecurityProfile security) {
        throw new UnsupportedOperationException();
    }

    default void updateLocation(final DeviceLocation location) {
        throw new UnsupportedOperationException();
    }

    void updateOwnership(final OwnershipProfile ownership);

    void updateDeviceType(final DeviceType deviceType);

    void update(final DeviceChanges changes);

    default void changeVersion(final String version) {
        updateVersion(version);
    }
}
