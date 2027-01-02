package com.warehouse.terminal.infrastructure.adapter.secondary.mapper;

import java.time.Instant;

import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.Mobile;
import com.warehouse.terminal.domain.model.device.Scanner;
import com.warehouse.terminal.domain.model.device.Terminal;
import com.warehouse.terminal.domain.vo.DeviceHardware;
import com.warehouse.terminal.domain.vo.DeviceIdentity;
import com.warehouse.terminal.domain.vo.DeviceLocation;
import com.warehouse.terminal.domain.vo.DeviceNetwork;
import com.warehouse.terminal.domain.vo.DeviceSnapshot;
import com.warehouse.terminal.domain.vo.DeviceSoftware;
import com.warehouse.terminal.domain.vo.SecurityProfile;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.DeviceEntityState;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.Hardware;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.Identity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.Location;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.MobileEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.Network;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.Ownership;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.ScannerEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.Security;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.Software;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.TerminalEntity;

import org.springframework.stereotype.Component;

@Component
public class ModelToEntityMapper {

    public TerminalEntity map(final Terminal terminal) {
        final TerminalEntity entity = new TerminalEntity(mapState(terminal));
        entity.assignTenant(terminal.tenantId());
        return entity;
    }

    public MobileEntity map(final Mobile mobile) {
        final MobileEntity entity = new MobileEntity(mapState(mobile));
        entity.assignTenant(mobile.tenantId());
        return entity;
    }

    public ScannerEntity map(final Scanner scanner) {
        final ScannerEntity entity = new ScannerEntity(mapState(scanner));
        entity.assignTenant(scanner.tenantId());
        return entity;
    }

    private DeviceEntityState mapState(final Device device) {
        final DeviceSnapshot snapshot = device.toSnapshot();
        final Instant updatedAt = snapshot.updatedAt() != null ? snapshot.updatedAt() : Instant.now();
        return new DeviceEntityState(
                snapshot.deviceId(),
                snapshot.externalDeviceId() != null ? snapshot.externalDeviceId() : ExternalId.generateId(),
                snapshot.deviceType(),
                snapshot.status(),
                snapshot.createdAt() != null ? snapshot.createdAt() : Instant.now(),
                updatedAt,
                device.userId(),
                device.departmentCode(),
                snapshot.version(),
                snapshot.lastUpdate() != null ? snapshot.lastUpdate() : updatedAt,
                snapshot.active(),
                mapIdentity(snapshot.identity()),
                mapHardware(snapshot.hardware()),
                mapSoftware(snapshot.software()),
                snapshot.software() != null ? snapshot.software().installedApps() : null,
                mapNetwork(snapshot.network()),
                mapSecurity(snapshot.security()),
                mapLocation(snapshot.location()),
                mapOwnership(snapshot.ownership()),
                snapshot.scanType(),
                snapshot.scannerType());
    }

    private Identity mapIdentity(final DeviceIdentity identity) {
        if (identity == null) {
            return null;
        }
        return new Identity(
                identity.hardwareUuid(),
                identity.serialNumber(),
                identity.imei(),
                identity.macAddress(),
                identity.assetTag(),
                identity.barcode(),
                identity.externalSystemId(),
                identity.mdmDeviceId());
    }

    private Hardware mapHardware(final DeviceHardware hardware) {
        if (hardware == null) {
            return null;
        }
        return new Hardware(
                hardware.manufacturer(),
                hardware.model(),
                hardware.productName(),
                hardware.cpu(),
                hardware.ramMb(),
                hardware.storageMb(),
                hardware.screenResolution(),
                hardware.hasScanner(),
                hardware.hasCamera(),
                hardware.hasNfc(),
                hardware.hasGps(),
                hardware.ruggedized());
    }

    private Software mapSoftware(final DeviceSoftware software) {
        if (software == null) {
            return null;
        }
        return new Software(
                software.osName(),
                software.osVersion(),
                software.firmwareVersion(),
                software.kernelVersion(),
                software.bootloaderVersion(),
                software.appVersion(),
                software.buildNumber(),
                software.rooted(),
                software.developerModeEnabled());
    }

    private Network mapNetwork(final DeviceNetwork network) {
        if (network == null) {
            return null;
        }
        return new Network(
                network.ipAddress(),
                network.publicIpAddress(),
                network.networkType(),
                network.carrier(),
                network.simSerial(),
                network.roaming(),
                network.vpnConnected(),
                network.wifiSsid(),
                network.bluetoothMac());
    }

    private Security mapSecurity(final SecurityProfile security) {
        if (security == null) {
            return null;
        }
        return new Security(
                security.encrypted(),
                security.secureBootEnabled(),
                security.tamperDetected(),
                security.screenLockEnabled(),
                security.biometricEnabled(),
                security.compromised(),
                security.failedLoginAttempts(),
                security.lastSecurityScanAt(),
                security.securityPolicyVersion(),
                security.certificateFingerprint());
    }

    private Location mapLocation(final DeviceLocation location) {
        if (location == null) {
            return null;
        }
        return new Location(
                location.latitude(),
                location.longitude(),
                location.altitude(),
                location.accuracyMeters(),
                location.lastKnownAddress(),
                location.geoZone(),
                location.gpsEnabled(),
                location.lastLocationUpdateAt());
    }

    private Ownership mapOwnership(final OwnershipProfile ownership) {
        if (ownership == null) {
            return null;
        }
        return new Ownership(
                ownership.previousUserId(),
                ownership.teamId(),
                ownership.vehicleId(),
                ownership.assignedRole(),
                ownership.assignedAt(),
                ownership.unassignedAt(),
                ownership.assignmentMode());
    }
}
