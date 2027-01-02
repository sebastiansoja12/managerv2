package com.warehouse.terminal.domain.vo;

import java.util.Set;

public record DeviceSoftware(
        String appVersion,
        String bootloaderVersion,
        String buildNumber,
        Boolean developerModeEnabled,
        String firmwareVersion,
        Set<String> installedApps,
        String kernelVersion,
        String osName,
        String osVersion,
        Boolean rooted
) {

    public static DeviceSoftware empty() {
        return new DeviceSoftware(null, null, null, null, null, null, null, null, null, null);
    }

    public static DeviceSoftware of(final String osName, final String osVersion, final String appVersion) {
        return new DeviceSoftware(appVersion, null, null, null, null, null, null, osName, osVersion, null);
    }

    public DeviceSoftware withAppVersion(final String appVersion) {
        return new DeviceSoftware(appVersion, bootloaderVersion, buildNumber, developerModeEnabled,
                firmwareVersion, installedApps, kernelVersion, osName, osVersion, rooted);
    }

    public DeviceSoftware merge(final DeviceSoftware changes) {
        return new DeviceSoftware(
                changes.appVersion != null ? changes.appVersion : this.appVersion,
                changes.bootloaderVersion != null ? changes.bootloaderVersion : this.bootloaderVersion,
                changes.buildNumber != null ? changes.buildNumber : this.buildNumber,
                changes.developerModeEnabled != null ? changes.developerModeEnabled : this.developerModeEnabled,
                changes.firmwareVersion != null ? changes.firmwareVersion : this.firmwareVersion,
                changes.installedApps != null ? changes.installedApps : this.installedApps,
                changes.kernelVersion != null ? changes.kernelVersion : this.kernelVersion,
                changes.osName != null ? changes.osName : this.osName,
                changes.osVersion != null ? changes.osVersion : this.osVersion,
                changes.rooted != null ? changes.rooted : this.rooted
        );
    }
}
