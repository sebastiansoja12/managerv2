package com.warehouse.terminal.domain.vo;

public record DeviceHardware(
        String cpu,
        Boolean hasCamera,
        Boolean hasGps,
        Boolean hasNfc,
        Boolean hasScanner,
        String manufacturer,
        String model,
        String productName,
        Integer ramMb,
        Boolean ruggedized,
        String screenResolution,
        Integer storageMb
) {

    public static DeviceHardware empty() {
        return new DeviceHardware(null, null, null, null, null, null, null, null, null, null, null, null);
    }

    public static DeviceHardware of(final String manufacturer, final String model) {
        return new DeviceHardware(null, null, null, null, null, manufacturer, model, null, null, null, null, null);
    }

    public DeviceHardware merge(final DeviceHardware changes) {
        return new DeviceHardware(
                changes.cpu != null ? changes.cpu : this.cpu,
                changes.hasCamera != null ? changes.hasCamera : this.hasCamera,
                changes.hasGps != null ? changes.hasGps : this.hasGps,
                changes.hasNfc != null ? changes.hasNfc : this.hasNfc,
                changes.hasScanner != null ? changes.hasScanner : this.hasScanner,
                changes.manufacturer != null ? changes.manufacturer : this.manufacturer,
                changes.model != null ? changes.model : this.model,
                changes.productName != null ? changes.productName : this.productName,
                changes.ramMb != null ? changes.ramMb : this.ramMb,
                changes.ruggedized != null ? changes.ruggedized : this.ruggedized,
                changes.screenResolution != null ? changes.screenResolution : this.screenResolution,
                changes.storageMb != null ? changes.storageMb : this.storageMb
        );
    }
}
