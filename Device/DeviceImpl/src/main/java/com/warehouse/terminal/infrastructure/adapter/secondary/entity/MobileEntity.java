package com.warehouse.terminal.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.BelongsToTenant;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Set;

@Entity
@Table(name = "mobiles")
public class MobileEntity extends BelongsToTenant {

    public DeviceId getId() {
        return deviceId;
    }

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "device_id"))
    private DeviceId deviceId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "external_device_id"))
    private ExternalId<String> externalDeviceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", nullable = false)
    private DeviceType deviceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DeviceStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "user_id"))
    private UserId userId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_code"))
    private DepartmentCode departmentCode;

    @Column(name = "version")
    private String version;

    @Column(name = "last_update")
    private Instant lastUpdate;

    @Column(name = "active")
    private Boolean active;

    @Embedded
    private Identity identity;

    @Embedded
    private Hardware hardware;

    @Embedded
    private Software software;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "mobile_installed_apps", joinColumns = @JoinColumn(name = "device_id"))
    @Column(name = "app_name")
    private Set<String> installedApps;

    @Embedded
    private Network network;

    @Embedded
    private Security security;

    @Embedded
    private Location location;

    @Embedded
    private Ownership ownership;

    protected MobileEntity() {
    }

    public MobileEntity(final DeviceId deviceId,
                        final ExternalId<String> externalDeviceId,
                        final DeviceType deviceType,
                        final DeviceStatus status,
                        final Instant createdAt,
                        final Instant updatedAt,
                        final UserId userId,
                        final DepartmentCode departmentCode,
                        final String version,
                        final Instant lastUpdate,
                        final Boolean active,
                        final Identity identity,
                        final Hardware hardware,
                        final Software software,
                        final Set<String> installedApps,
                        final Network network,
                        final Security security,
                        final Location location,
                        final Ownership ownership) {
        this.deviceId = deviceId;
        this.externalDeviceId = externalDeviceId;
        this.deviceType = deviceType;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.userId = userId;
        this.departmentCode = departmentCode;
        this.version = version;
        this.lastUpdate = lastUpdate;
        this.active = active;
        this.identity = identity;
        this.hardware = hardware;
        this.software = software;
        this.installedApps = installedApps;
        this.network = network;
        this.security = security;
        this.location = location;
        this.ownership = ownership;
    }

    @PrePersist
    void ensureDefaults() {
        if (this.deviceType == null) {
            this.deviceType = DeviceType.MOBILE;
        }
        if (this.status == null) {
            this.status = DeviceStatus.ACTIVE;
        }
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = Instant.now();
        }
        if (this.lastUpdate == null) {
            this.lastUpdate = this.updatedAt;
        }
        if (this.active == null) {
            this.active = DeviceStatus.ACTIVE.equals(this.status);
        }
    }

    public DeviceId getDeviceId() {
        return deviceId;
    }

    public ExternalId<String> getExternalDeviceId() {
        return externalDeviceId;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public UserId getUserId() {
        return userId;
    }

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public String getVersion() {
        return version;
    }

    public Instant getLastUpdate() {
        return lastUpdate;
    }

    public Boolean getActive() {
        return active;
    }

    public Identity getIdentity() {
        return identity;
    }

    public Hardware getHardware() {
        return hardware;
    }

    public Software getSoftware() {
        return software;
    }

    public Set<String> getInstalledApps() {
        return installedApps;
    }

    public Network getNetwork() {
        return network;
    }

    public Security getSecurity() {
        return security;
    }

    public Location getLocation() {
        return location;
    }

    public Ownership getOwnership() {
        return ownership;
    }
}
