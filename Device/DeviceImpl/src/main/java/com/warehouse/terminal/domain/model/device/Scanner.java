package com.warehouse.terminal.domain.model.device;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.EnumValue;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DeviceHandler;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.vo.*;

public class Scanner implements Device, DeviceHandler {

    private DeviceId deviceId;
    private ExternalId<String> externalDeviceId;
    private DeviceType deviceType;
    private DeviceStatus status;
    private DeviceIdentity identity;
    private DeviceHardware hardware;
    private DeviceNetwork network;
    private OwnershipProfile ownership;
    private ScanType scanType;
    private ScannerType scannerType;
    private Instant createdAt;
    private Instant updatedAt;

    Scanner(final DeviceId deviceId,
            final DeviceIdentity identity,
            final DeviceHardware hardware,
            final DeviceNetwork network,
            final OwnershipProfile ownership,
            final ScanType scanType,
            final ScannerType scannerType) {
        this.deviceId = deviceId;
        this.externalDeviceId = ExternalId.generateId();
        this.deviceType = DeviceType.SCANNER;
        this.status = DeviceStatus.ACTIVE;
        this.identity = identity;
        this.hardware = hardware;
        this.network = network;
        this.ownership = ownership;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.scanType = scanType;
        this.scannerType = scannerType;
    }

    private Scanner(final DeviceId deviceId,
                    final ExternalId<String> externalDeviceId,
                    final DeviceType deviceType,
                    final DeviceStatus status,
                    final DeviceIdentity identity,
                    final DeviceHardware hardware,
                    final DeviceNetwork network,
                    final OwnershipProfile ownership,
                    final Instant createdAt,
                    final Instant updatedAt,
                    final ScanType scanType,
                    final ScannerType scannerType) {
        this.deviceId = deviceId;
        this.externalDeviceId = externalDeviceId;
        this.deviceType = deviceType;
        this.status = status;
        this.identity = identity;
        this.hardware = hardware;
        this.network = network;
        this.ownership = ownership;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.scanType = scanType;
        this.scannerType = scannerType;
    }

    public static Scanner rehydrate(final DeviceSnapshot snapshot) {
        return new Scanner(
                snapshot.deviceId(),
                snapshot.externalDeviceId(),
                snapshot.deviceType(),
                snapshot.status(),
                snapshot.identity(),
                snapshot.hardware(),
                snapshot.network(),
                snapshot.ownership(),
                snapshot.createdAt(),
                snapshot.updatedAt(),
                snapshot.scanType(),
                snapshot.scannerType());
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
        throw new UnsupportedOperationException();
    }

    @Override
    public DeviceNetwork network() {
        return network;
    }

    @Override
    public SecurityProfile security() {
        throw new UnsupportedOperationException();
    }

    @Override
    public DeviceLocation location() {
        throw new UnsupportedOperationException();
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
                null,
                this.network,
                null,
                null,
                this.ownership,
                null,
                this.createdAt,
                this.updatedAt,
                lastUpdate(),
                isActive(),
                this.scanType,
                this.scannerType
        );
    }

    public ScanType scanType() {
        return scanType;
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
        return null;
    }

    @Override
    public Instant lastUpdate() {
        return this.updatedAt;
    }

    @Override
    public Boolean isActive() {
        return DeviceStatus.ACTIVE.equals(this.status);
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

    public ScannerType scannerType() {
        return scannerType;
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
            updateStatus(DeviceStatus.ACTIVE);
        } else if (Boolean.FALSE.equals(active)) {
            updateStatus(DeviceStatus.BLOCKED);
        }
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
    public void updateNetwork(final DeviceNetwork network) {
        this.network = this.network.merge(network);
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
    public void assignUser(final UserId userId) {
        ensureOwnership().reassignTo(userId, Instant.now());
        markAsModified();
    }

    @Override
    public void changeVersion(final String version) {
        updateVersion(version);
    }

    @Override
    public void updateVersion(final String version) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void updateDeviceType(final DeviceType deviceType) {
        this.deviceType = deviceType;
        markAsModified();
    }

    private void markAsModified() {
        this.updatedAt = Instant.now();
    }

    private OwnershipProfile ensureOwnership() {
        if (this.ownership == null) {
            this.ownership = OwnershipProfile.initializeOwnership("", null, null, null, null);
        }
        return this.ownership;
    }

    @Override
    public boolean canHandle(final DeviceType deviceType) {
        return DeviceType.SCANNER.equals(deviceType);
    }

    public enum ScanType implements EnumValue {
        BARCODE, QRCODE
    }

    public enum ScannerType implements EnumValue {
        HANDHELD,
        WRIST_WORN,
        RING,
        GLOVE,
        FIXED,
        VEHICLE
    }
}
