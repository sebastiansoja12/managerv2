package com.warehouse.terminal.domain.vo;

import java.util.UUID;

public record DeviceIdentity(
        String assetTag,
        String barcode,
        String externalSystemId,
        UUID hardwareUuid,
        String imei,
        String macAddress,
        String mdmDeviceId,
        String serialNumber
) {

    public static DeviceIdentity empty() {
        return new DeviceIdentity(null, null, null, null, null, null, null, null);
    }

    public static DeviceIdentity ofExternalSystem(final String externalSystemId) {
        return new DeviceIdentity(null, null, externalSystemId, null, null, null, null, null);
    }

    public DeviceIdentity merge(final DeviceIdentity changes) {
        return new DeviceIdentity(
                changes.assetTag != null ? changes.assetTag : this.assetTag,
                changes.barcode != null ? changes.barcode : this.barcode,
                changes.externalSystemId != null ? changes.externalSystemId : this.externalSystemId,
                changes.hardwareUuid != null ? changes.hardwareUuid : this.hardwareUuid,
                changes.imei != null ? changes.imei : this.imei,
                changes.macAddress != null ? changes.macAddress : this.macAddress,
                changes.mdmDeviceId != null ? changes.mdmDeviceId : this.mdmDeviceId,
                changes.serialNumber != null ? changes.serialNumber : this.serialNumber
        );
    }
}
