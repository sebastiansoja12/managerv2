package com.warehouse.terminal.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;

public class DeviceVersion {

    private Long id;

    private DeviceType deviceType;

    private String version;

    private DeviceId deviceId;

    private Instant lastUpdate;

	public DeviceVersion(final Long id,
                         final DeviceType deviceType,
                         final String version,
                         final DeviceId deviceId,
                         final Instant lastUpdate) {
        this.id = id;
        this.deviceType = deviceType;
        this.version = version;
        this.deviceId = deviceId;
        this.lastUpdate = lastUpdate;
    }

    public DeviceVersion(final DeviceType deviceType, final String version, final DeviceId deviceId) {
        this.deviceType = deviceType;
        this.version = version;
        this.deviceId = deviceId;
    }

    public DeviceVersion(final String version, final DeviceId deviceId) {
        this.version = version;
        this.deviceId = deviceId;
    }

    public Long id() {
        return id;
    }

    public DeviceType deviceType() {
        return deviceType;
    }

    public void updateDeviceType(final DeviceType deviceType) {
        this.deviceType = deviceType;
        markAsModified();
    }

    public String version() {
        return version;
    }

    public void updateVersion(final String version) {
        this.version = version;
        markAsModified();
    }

    public DeviceId deviceId() {
        return deviceId;
    }

    public Instant lastUpdate() {
        return lastUpdate;
    }

    public void markAsModified() {
        this.lastUpdate = Instant.now();
    }
}
