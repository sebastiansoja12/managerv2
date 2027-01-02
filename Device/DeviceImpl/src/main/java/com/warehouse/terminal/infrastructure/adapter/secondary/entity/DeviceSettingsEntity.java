package com.warehouse.terminal.infrastructure.adapter.secondary.entity;


import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.model.DeviceSettings;
import jakarta.persistence.*;

@Entity
@Table(name = "device_settings")
public class DeviceSettingsEntity {

    @Id
    @Column(name = "device_settings_id", nullable = false, updatable = false)
    private String deviceSettingsId;

    @Column(name = "device_id", nullable = false, unique = true)
    @AttributeOverride(name = "value", column = @Column(name = "device_id"))
    private DeviceId deviceId;

    @Column(name = "cross_courier_delivery", nullable = false)
    private Boolean crossCourierDelivery;

    @Column(name = "validate_responsible_user", nullable = false)
    private Boolean validateResponsibleUser;

    @Column(name = "validate_department_code", nullable = false)
    private Boolean validateDepartmentCode;

    protected DeviceSettingsEntity() {
    }

    public DeviceSettingsEntity(final String deviceSettingsId,
                                final DeviceId deviceId,
                                final Boolean crossCourierDelivery,
                                final Boolean validateResponsibleUser,
                                final Boolean validateDepartmentCode) {
        this.deviceSettingsId = deviceSettingsId;
        this.deviceId = deviceId;
        this.crossCourierDelivery = crossCourierDelivery;
        this.validateResponsibleUser = validateResponsibleUser;
        this.validateDepartmentCode = validateDepartmentCode;
    }

    public static DeviceSettingsEntity from(final DeviceSettings deviceSettings, final String deviceSettingsId) {
        return new DeviceSettingsEntity(deviceSettingsId, deviceSettings.deviceId(), deviceSettings.crossCourierDelivery(),
                deviceSettings.validateResponsibleUser(), deviceSettings.validateDepartmentCode());
    }

    public String getDeviceSettingsId() {
        return deviceSettingsId;
    }

    public DeviceId getDeviceId() {
        return deviceId;
    }

    public Boolean getCrossCourierDelivery() {
        return crossCourierDelivery;
    }

    public Boolean getValidateResponsibleUser() {
        return validateResponsibleUser;
    }

    public Boolean getValidateDepartmentCode() {
        return validateDepartmentCode;
    }
}
