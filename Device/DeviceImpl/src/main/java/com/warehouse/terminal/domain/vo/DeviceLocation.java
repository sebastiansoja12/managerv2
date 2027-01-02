package com.warehouse.terminal.domain.vo;

import java.time.Instant;

import com.warehouse.terminal.domain.model.Department;

public record DeviceLocation(
        Double latitude,
        Double longitude,
        Double altitude,
        Float accuracyMeters,
        String lastKnownAddress,
        String geoZone,
        Boolean gpsEnabled,
        Instant lastLocationUpdateAt
) {

    public static DeviceLocation empty() {
        return new DeviceLocation(null, null, null, null, null, null, null, null);
    }

    public static DeviceLocation initializeLocation(final Department.Coordinates coordinates,
                                                    final String lastKnownAddress,
                                                    final String geoZone,
                                                    final boolean gpsEnabled) {
        return new DeviceLocation(coordinates.latitude(), coordinates.longitude(), null, null, lastKnownAddress,
                geoZone, gpsEnabled, Instant.now());
    }

    public DeviceLocation merge(final DeviceLocation changes) {
        return new DeviceLocation(
                changes.latitude != null ? changes.latitude : this.latitude,
                changes.longitude != null ? changes.longitude : this.longitude,
                changes.altitude != null ? changes.altitude : this.altitude,
                changes.accuracyMeters != null ? changes.accuracyMeters : this.accuracyMeters,
                changes.lastKnownAddress != null ? changes.lastKnownAddress : this.lastKnownAddress,
                changes.geoZone != null ? changes.geoZone : this.geoZone,
                changes.gpsEnabled != null ? changes.gpsEnabled : this.gpsEnabled,
                changes.lastLocationUpdateAt != null ? changes.lastLocationUpdateAt : this.lastLocationUpdateAt
        );
    }
}
