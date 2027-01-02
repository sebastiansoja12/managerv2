package com.warehouse.terminal.domain.model.device;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DeviceHandler;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.vo.*;

public class Terminal implements Device, DeviceHandler {
    private DeviceId deviceId;
    private ExternalId<String> externalDeviceId;
    private DeviceType deviceType;
    private DeviceStatus status;
    private DeviceIdentity identity;
    private DeviceHardware hardware;
    private DeviceSoftware software;
    private DeviceNetwork network;
    private SecurityProfile security;
    private DeviceLocation location;
    private OwnershipProfile ownership;
    private Instant createdAt;
    private Instant updatedAt;

    private String version;
    private Instant lastUpdate;

    Terminal(final DeviceId deviceId,
             final DeviceIdentity identity,
             final DeviceHardware hardware,
             final DeviceSoftware software,
             final DeviceNetwork network,
             final DeviceLocation location,
             final OwnershipProfile ownership) {
        this(new DeviceSnapshot(
                deviceId,
                ExternalId.generateId(),
                DeviceType.TERMINAL,
                DeviceStatus.ACTIVE,
                identity,
                hardware,
                software,
                network,
                SecurityProfile.empty(),
                location,
                ownership,
                software != null ? software.appVersion() : null,
                Instant.now(),
                Instant.now(),
                Instant.now(),
                true,
                null,
                null));
    }

    private Terminal(final DeviceSnapshot snapshot) {
        this.deviceId = snapshot.deviceId();
        this.externalDeviceId = snapshot.externalDeviceId();
        this.deviceType = snapshot.deviceType();
        this.status = snapshot.status();
        this.identity = snapshot.identity();
        this.hardware = snapshot.hardware();
        this.software = snapshot.software();
        this.network = snapshot.network();
        this.security = snapshot.security();
        this.location = snapshot.location();
        this.ownership = snapshot.ownership();
        this.createdAt = snapshot.createdAt();
        this.updatedAt = snapshot.updatedAt();
        this.version = snapshot.version();
        this.lastUpdate = snapshot.lastUpdate();
    }

    public static Terminal rehydrate(final DeviceSnapshot snapshot) {
        return new Terminal(snapshot);
    }

    public DeviceId terminalId() {
        return deviceId;
    }

    @Override
    public DeviceId deviceId() {
        return deviceId;
    }

    @Override
    public ExternalId<String> externalDeviceId() {
        return externalDeviceId;
    }

    @Override
    public DeviceType deviceType() {
        return deviceType;
    }

    @Override
    public DeviceStatus status() {
        return status;
    }

    @Override
    public DeviceIdentity identity() {
        return identity;
    }

    @Override
    public DeviceHardware hardware() {
        return hardware;
    }

    @Override
    public DeviceSoftware software() {
        return software;
    }

    @Override
    public DeviceNetwork network() {
        return network;
    }

    @Override
    public SecurityProfile security() {
        return security;
    }

    @Override
    public DeviceLocation location() {
        return location;
    }

    @Override
    public OwnershipProfile ownership() {
        return ownership;
    }

    @Override
    public Instant createdAt() {
        return createdAt;
    }

    @Override
    public Instant updatedAt() {
        return updatedAt;
    }

    @Override
    public DeviceSnapshot toSnapshot() {
        return new DeviceSnapshot(
                this.deviceId,
                this.externalDeviceId,
                this.deviceType,
                this.status,
                this.identity,
                this.hardware,
                this.software,
                this.network,
                this.security,
                this.location,
                this.ownership,
                this.version,
                this.createdAt,
                this.updatedAt,
                this.lastUpdate,
                isActive(),
                null,
                null
        );
    }

    public UserId username() {
        return userId();
    }

    @Override
    public UserId userId() {
        return this.ownership != null ? this.ownership.userId() : null;
    }

    @Override
    public DepartmentCode departmentCode() {
        return this.ownership != null ? this.ownership.departmentCode() : null;
    }

    @Override
    public String version() {
        return version;
    }

    @Override
    public Instant lastUpdate() {
        return lastUpdate;
    }

    @Override
    public void update(final DeviceChanges changes) {
        if (changes.deviceType() != null) {
            updateDeviceType(changes.deviceType());
        }
        if (changes.active() != null) {
            updateActive(changes.active());
        }
        if (changes.status() != null) {
            updateStatus(changes.status());
        }
        if (changes.identity() != null) {
            updateIdentity(changes.identity());
        }
        if (changes.hardware() != null) {
            updateHardware(changes.hardware());
        }
        if (changes.software() != null) {
            updateSoftware(changes.software());
        }
        if (changes.network() != null) {
            updateNetwork(changes.network());
        }
        if (changes.security() != null) {
            updateSecurity(changes.security());
        }
        if (changes.location() != null) {
            updateLocation(changes.location());
        }
        if (changes.ownership() != null) {
            updateOwnership(changes.ownership());
        }
        if (changes.userId() != null) {
            assignUser(changes.userId());
        }
        if (changes.departmentCode() != null) {
            assignDepartmentCode(changes.departmentCode());
        }
        if (changes.version() != null) {
            updateVersion(changes.version());
        }
    }

    @Override
    public void assignDepartmentCode(final DepartmentCode departmentCode) {
        ensureOwnership().assignDepartment(departmentCode);
        markAsModified();
    }

    @Override
    public void updateStatus(final DeviceStatus status) {
        this.status = status;
        markAsModified();
    }

    @Override
    public void updateActive(final Boolean active) {
        if (Boolean.TRUE.equals(active)) {
            this.status = DeviceStatus.ACTIVE;
        } else if (Boolean.FALSE.equals(active)) {
            this.status = DeviceStatus.BLOCKED;
        }
        markAsModified();
    }

    @Override
    public void updateIdentity(final DeviceIdentity identity) {
        if (this.identity == null) {
            this.identity = identity;
        } else {
            this.identity = this.identity.merge(identity);
        }
        markAsModified();
    }

    @Override
    public void updateHardware(final DeviceHardware hardware) {
        if (this.hardware == null) {
            this.hardware = hardware;
        } else {
            this.hardware = this.hardware.merge(hardware);
        }
        markAsModified();
    }

    @Override
    public void updateSoftware(final DeviceSoftware software) {
        if (this.software == null) {
            this.software = software;
        } else {
            this.software = this.software.merge(software);
        }
        this.version = this.software.appVersion();
        markAsModified();
    }

    @Override
    public void updateNetwork(final DeviceNetwork network) {
        this.network = this.network.merge(network);
    }

    @Override
    public void updateSecurity(final SecurityProfile security) {
        if (this.security == null) {
            this.security = security;
        } else {
            this.security = this.security.merge(security);
        }
        markAsModified();
    }

    @Override
    public void updateLocation(final DeviceLocation location) {
        if (this.location == null) {
            this.location = location;
        } else {
            this.location = this.location.merge(location);
        }
        markAsModified();
    }

    @Override
    public void updateOwnership(final OwnershipProfile ownership) {
        if (this.ownership == null) {
            this.ownership = ownership;
        } else {
            this.ownership.update(ownership);
        }
        markAsModified();
    }

    @Override
    public void updateDeviceType(final DeviceType deviceType) {
        this.deviceType = deviceType;
        markAsModified();
    }

    private void markAsModified() {
        this.lastUpdate = Instant.now();
        this.updatedAt = Instant.now();
    }

    @Override
    public void updateVersion(final String version) {
        this.version = version;
        this.software = (this.software == null ? DeviceSoftware.empty() : this.software).withAppVersion(version);
        markAsModified();
    }

    @Override
    public void assignUser(final UserId userId) {
        ensureOwnership().reassignTo(userId, Instant.now());
        markAsModified();
    }

    @Override
    public boolean canHandle(final DeviceType deviceType) {
        return DeviceType.TERMINAL.equals(deviceType);
    }

    private OwnershipProfile ensureOwnership() {
        if (this.ownership == null) {
            this.ownership = OwnershipProfile.initializeOwnership("", null, null, null, null);
        }
        return this.ownership;
    }
}
