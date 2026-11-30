package com.warehouse.terminal.information;

import java.util.Objects;

import com.warehouse.terminal.response.DeviceUpToDate;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "Device")
@XmlAccessorType(XmlAccessType.FIELD)
public class Device {

    @XmlElement(name = "Version")
    private String version;

    @XmlElement(name = "DeviceID")
    private String deviceId;

    @XmlElement(name = "ResponsibleUser")
    private String username;

    @XmlElement(name = "DepartmentCode")
    private String departmentCode;

    @XmlElement(name = "DeviceUserType")
    private String deviceUserType;

    @XmlElement(name = "DeviceType")
    private String deviceType;

    @XmlElement(name = "DeviceUpToDate")
    private DeviceUpToDate deviceUpToDate;

    public Device() {
    }

    public Device(final String version,
                  final String deviceId,
                  final String username,
                  final String departmentCode,
                  final String deviceUserType,
                  final String deviceType,
                  final DeviceUpToDate deviceUpToDate) {
        this.version = version;
        this.deviceId = deviceId;
        this.username = username;
        this.departmentCode = departmentCode;
        this.deviceUserType = deviceUserType;
        this.deviceType = deviceType;
        this.deviceUpToDate = deviceUpToDate;
    }

    public String getVersion() {
        return version;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getUsername() {
        return username;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getDeviceUserType() {
        return deviceUserType;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public DeviceUpToDate getDeviceUpToDate() {
        return deviceUpToDate;
    }

    public void setVersion(final String version) {
        this.version = version;
    }

    public void setDeviceId(final String deviceId) {
        this.deviceId = deviceId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setDepartmentCode(final String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public void setDeviceUserType(final String deviceUserType) {
        this.deviceUserType = deviceUserType;
    }

    public void setDeviceType(final String deviceType) {
        this.deviceType = deviceType;
    }

    public void setDeviceUpToDate(final DeviceUpToDate deviceUpToDate) {
        this.deviceUpToDate = deviceUpToDate;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Device other)) {
            return false;
        }
        return Objects.equals(version, other.version)
                && Objects.equals(deviceId, other.deviceId)
                && Objects.equals(username, other.username)
                && Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(deviceUserType, other.deviceUserType)
                && Objects.equals(deviceType, other.deviceType)
                && Objects.equals(deviceUpToDate, other.deviceUpToDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(version, deviceId, username, departmentCode, deviceUserType, deviceType, deviceUpToDate);
    }

    @Override
    public String toString() {
        return "Device(version=" + version
                + ", deviceId=" + deviceId
                + ", username=" + username
                + ", departmentCode=" + departmentCode
                + ", deviceUserType=" + deviceUserType
                + ", deviceType=" + deviceType
                + ", deviceUpToDate=" + deviceUpToDate + ")";
    }
}
