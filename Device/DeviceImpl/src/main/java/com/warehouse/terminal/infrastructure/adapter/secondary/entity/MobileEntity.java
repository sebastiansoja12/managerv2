package com.warehouse.terminal.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.BelongsToOperator;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Set;

@Entity
@Table(name = "mobiles")
public class MobileEntity extends BelongsToOperator {

    public DeviceId getId() {
        return deviceId;
    }

    public void setId(final DeviceId deviceId) {
        this.deviceId = deviceId;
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

    public MobileEntity() {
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

    public void setDeviceId(final DeviceId deviceId) {
        this.deviceId = deviceId;
    }

    public void setExternalDeviceId(final ExternalId<String> externalDeviceId) {
        this.externalDeviceId = externalDeviceId;
    }

    public void setDeviceType(final DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public void setStatus(final DeviceStatus status) {
        this.status = status;
    }

    public void setCreatedAt(final Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setUserId(final UserId userId) {
        this.userId = userId;
    }

    public void setDepartmentCode(final DepartmentCode departmentCode) {
        this.departmentCode = departmentCode;
    }

    public void setVersion(final String version) {
        this.version = version;
    }

    public void setLastUpdate(final Instant lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    public void setActive(final Boolean active) {
        this.active = active;
    }

    public void setIdentity(final Identity identity) {
        this.identity = identity;
    }

    public void setHardware(final Hardware hardware) {
        this.hardware = hardware;
    }

    public void setSoftware(final Software software) {
        this.software = software;
    }

    public void setInstalledApps(final Set<String> installedApps) {
        this.installedApps = installedApps;
    }

    public void setNetwork(final Network network) {
        this.network = network;
    }

    public void setSecurity(final Security security) {
        this.security = security;
    }

    public void setLocation(final Location location) {
        this.location = location;
    }

    public void setOwnership(final Ownership ownership) {
        this.ownership = ownership;
    }
}
