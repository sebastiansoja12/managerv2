package com.warehouse.terminal.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.model.DeviceVersion;

import jakarta.persistence.*;

@Entity
@Table(name = "device_version")
public class DeviceVersionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", nullable = false)
    private DeviceType deviceType;

    @Column(name = "version", nullable = false)
    private String version;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "device_id", nullable = false))
    private DeviceId deviceId;

    @Column(name = "last_update", nullable = false)
    private Instant lastUpdate;

    protected DeviceVersionEntity() {
    }

    public DeviceVersionEntity(final Long id, final DeviceType deviceType, final String version, final DeviceId deviceId) {
        this.id = id;
        this.deviceType = deviceType;
        this.version = version;
        this.deviceId = deviceId;
        this.lastUpdate = Instant.now();
    }

    public static DeviceVersionEntity from(final DeviceVersion deviceVersion) {
        return new DeviceVersionEntity(deviceVersion.id(), deviceVersion.deviceType(), deviceVersion.version(),
                deviceVersion.deviceId());
    }

    public Instant getLastUpdate() {
        return lastUpdate;
    }

    public Long getId() {
        return id;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public String getVersion() {
        return version;
    }

    public DeviceId getDeviceId() {
        return deviceId;
    }
}
