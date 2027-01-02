package com.warehouse.terminal.application.port.primary.command;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.DeviceUserType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.Scanner;
import com.warehouse.terminal.domain.vo.*;

public class DeviceCreateCommand {
    private UserId userId;
    private SupplierCode supplierCode;
    private String version;
    private DeviceUserType deviceUserType;
    private DepartmentCode departmentCode;
    private DeviceType deviceType;
    private Scanner.ScanType scanType;
    private Scanner.ScannerType scannerType;
    private DeviceIdentity identity;
    private DeviceHardware hardware;
    private DeviceSoftware software;
    private DeviceNetwork network;
    private SecurityProfile security;
    private DeviceLocation location;
    private OwnershipProfile ownership;

    public DeviceCreateCommand(
            final UserId userId,
            final SupplierCode supplierCode,
            final String version,
            final DeviceUserType deviceUserType,
            final DepartmentCode departmentCode,
            final DeviceType deviceType,
            final Scanner.ScanType scanType,
            final Scanner.ScannerType scannerType,
            final DeviceIdentity identity,
            final DeviceHardware hardware,
            final DeviceSoftware software,
            final DeviceNetwork network,
            final SecurityProfile security,
            final DeviceLocation location,
            final OwnershipProfile ownership) {
        this.userId = userId;
        this.supplierCode = supplierCode;
        this.version = version;
        this.deviceUserType = deviceUserType;
        this.departmentCode = departmentCode;
        this.deviceType = deviceType;
        this.scanType = scanType;
        this.scannerType = scannerType;
        this.identity = identity;
        this.hardware = hardware;
        this.software = software;
        this.network = network;
        this.security = security;
        this.location = location;
        this.ownership = ownership;
    }

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(final DepartmentCode departmentCode) {
        this.departmentCode = departmentCode;
    }

    public SupplierCode getSupplierCode() {
        return supplierCode;
    }

    public void setSupplierCode(final SupplierCode supplierCode) {
        this.supplierCode = supplierCode;
    }

    public UserId getUserId() {
        return userId;
    }

    public void setUserId(final UserId userId) {
        this.userId = userId;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(final String version) {
        this.version = version;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(final DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public DeviceUserType getDeviceUserType() {
        return deviceUserType;
    }

    public DeviceHardware getHardware() {
        return hardware;
    }

    public Scanner.ScanType getScanType() {
        return scanType;
    }

    public Scanner.ScannerType getScannerType() {
        return scannerType;
    }

    public DeviceIdentity getIdentity() {
        return identity;
    }

    public DeviceLocation getLocation() {
        return location;
    }

    public DeviceNetwork getNetwork() {
        return network;
    }

    public OwnershipProfile getOwnership() {
        return ownership;
    }

    public SecurityProfile getSecurity() {
        return security;
    }

    public DeviceSoftware getSoftware() {
        return software;
    }

    public static DeviceCreateCommandBuilder builder() {
        return new DeviceCreateCommandBuilder();
    }

    public static class DeviceCreateCommandBuilder {

        private UserId userId;
        private SupplierCode supplierCode;
        private String version;
        private DeviceUserType deviceUserType;
        private DepartmentCode departmentCode;
        private DeviceType deviceType;
        private Scanner.ScanType scanType;
        private Scanner.ScannerType scannerType;
        private DeviceIdentity identity;
        private DeviceHardware hardware;
        private DeviceSoftware software;
        private DeviceNetwork network;
        private SecurityProfile security;
        private DeviceLocation location;
        private OwnershipProfile ownership;

        DeviceCreateCommandBuilder() {
        }

        public DeviceCreateCommandBuilder userId(final UserId userId) {
            this.userId = userId;
            return this;
        }

        public DeviceCreateCommandBuilder supplierCode(final SupplierCode supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public DeviceCreateCommandBuilder version(final String version) {
            this.version = version;
            return this;
        }

        public DeviceCreateCommandBuilder deviceUserType(final DeviceUserType deviceUserType) {
            this.deviceUserType = deviceUserType;
            return this;
        }

        public DeviceCreateCommandBuilder departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public DeviceCreateCommandBuilder deviceType(final DeviceType deviceType) {
            this.deviceType = deviceType;
            return this;
        }

        public DeviceCreateCommandBuilder scanType(final Scanner.ScanType scanType) {
            this.scanType = scanType;
            return this;
        }

        public DeviceCreateCommandBuilder scannerType(final Scanner.ScannerType scannerType) {
            this.scannerType = scannerType;
            return this;
        }

        public DeviceCreateCommandBuilder identity(final DeviceIdentity identity) {
            this.identity = identity;
            return this;
        }

        public DeviceCreateCommandBuilder hardware(final DeviceHardware hardware) {
            this.hardware = hardware;
            return this;
        }

        public DeviceCreateCommandBuilder software(final DeviceSoftware software) {
            this.software = software;
            return this;
        }

        public DeviceCreateCommandBuilder network(final DeviceNetwork network) {
            this.network = network;
            return this;
        }

        public DeviceCreateCommandBuilder security(final SecurityProfile security) {
            this.security = security;
            return this;
        }

        public DeviceCreateCommandBuilder location(final DeviceLocation location) {
            this.location = location;
            return this;
        }

        public DeviceCreateCommandBuilder ownership(final OwnershipProfile ownership) {
            this.ownership = ownership;
            return this;
        }

        public DeviceCreateCommand build() {
            return new DeviceCreateCommand(userId, supplierCode, version, deviceUserType, departmentCode, deviceType, scanType, scannerType, identity, hardware, software, network, security, location, ownership);
        }
    }
}
