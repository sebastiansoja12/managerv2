package com.warehouse.terminal.domain.vo;

import com.warehouse.terminal.domain.enumeration.NetworkType;

public record DeviceNetwork(
        String bluetoothMac,
        String carrier,
        String ipAddress,
        NetworkType networkType,
        String publicIpAddress,
        Boolean roaming,
        String simSerial,
        Boolean vpnConnected,
        String wifiSsid
) {

    public static DeviceNetwork empty() {
        return new DeviceNetwork(null, null, null, null, null, null, null, null, null);
    }

    public DeviceNetwork merge(final DeviceNetwork changes) {
        return new DeviceNetwork(
                changes.bluetoothMac != null ? changes.bluetoothMac : this.bluetoothMac,
                changes.carrier != null ? changes.carrier : this.carrier,
                changes.ipAddress != null ? changes.ipAddress : this.ipAddress,
                changes.networkType != null ? changes.networkType : this.networkType,
                changes.publicIpAddress != null ? changes.publicIpAddress : this.publicIpAddress,
                changes.roaming != null ? changes.roaming : this.roaming,
                changes.simSerial != null ? changes.simSerial : this.simSerial,
                changes.vpnConnected != null ? changes.vpnConnected : this.vpnConnected,
                changes.wifiSsid != null ? changes.wifiSsid : this.wifiSsid
        );
    }
}
