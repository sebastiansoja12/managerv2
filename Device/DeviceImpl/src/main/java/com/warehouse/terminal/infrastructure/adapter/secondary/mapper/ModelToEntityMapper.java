package com.warehouse.terminal.infrastructure.adapter.secondary.mapper;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.Mobile;
import com.warehouse.terminal.domain.model.device.Scanner;
import com.warehouse.terminal.domain.model.device.Terminal;
import com.warehouse.terminal.domain.vo.DeviceHardware;
import com.warehouse.terminal.domain.vo.DeviceIdentity;
import com.warehouse.terminal.domain.vo.DeviceLocation;
import com.warehouse.terminal.domain.vo.DeviceNetwork;
import com.warehouse.terminal.domain.vo.SecurityProfile;
import com.warehouse.terminal.domain.vo.DeviceSoftware;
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
        final Instant updatedAt = terminal.updatedAt() != null ? terminal.updatedAt() : Instant.now();
        final TerminalEntity entity = new TerminalEntity(
                terminal.deviceId(),
                terminal.externalDeviceId() != null ? terminal.externalDeviceId() : ExternalId.generateId(),
                terminal.deviceType(),
                terminal.status(),
                terminal.createdAt() != null ? terminal.createdAt() : Instant.now(),
                updatedAt,
                terminal.userId(),
                terminal.departmentCode(),
                terminal.version(),
                terminal.lastUpdate() != null ? terminal.lastUpdate() : updatedAt,
                terminal.isActive(),
                mapIdentity(terminal.identity()),
                mapHardware(terminal.hardware()),
                mapSoftware(terminal.software()),
                mapNetwork(terminal.network()),
                mapSecurity(terminal.security()),
                mapLocation(terminal.location()),
                mapOwnership(terminal.ownership()));
        entity.assignTenant(resolveTenantId(terminal.ownership()));
        return entity;
    }

    public MobileEntity map(final Mobile mobile) {
        final Instant updatedAt = mobile.updatedAt() != null ? mobile.updatedAt() : Instant.now();
        final MobileEntity entity = new MobileEntity(
                mobile.deviceId(),
                mobile.externalDeviceId() != null ? mobile.externalDeviceId() : ExternalId.generateId(),
                mobile.deviceType(),
                mobile.status(),
                mobile.createdAt() != null ? mobile.createdAt() : Instant.now(),
                updatedAt,
                mobile.userId(),
                mobile.departmentCode(),
                mobile.version(),
                mobile.lastUpdate() != null ? mobile.lastUpdate() : updatedAt,
                mobile.isActive(),
                mapIdentity(mobile.identity()),
                mapHardware(mobile.hardware()),
                mapSoftware(mobile.software()),
                mobile.software() != null ? mobile.software().installedApps() : null,
                mapNetwork(mobile.network()),
                mapSecurity(mobile.security()),
                mapLocation(mobile.location()),
                mapOwnership(mobile.ownership()));
        entity.assignTenant(resolveTenantId(mobile.ownership()));
        return entity;
    }

    public ScannerEntity map(final Scanner scanner) {
        final Instant updatedAt = scanner.updatedAt() != null ? scanner.updatedAt() : Instant.now();
        final ScannerEntity entity = new ScannerEntity(
                scanner.deviceId(),
                scanner.externalDeviceId() != null ? scanner.externalDeviceId() : ExternalId.generateId(),
                scanner.deviceType(),
                scanner.status(),
                scanner.createdAt() != null ? scanner.createdAt() : Instant.now(),
                updatedAt,
                resolveScannerUserId(scanner),
                resolveScannerDepartmentCode(scanner),
                mapIdentity(scanner.identity()),
                mapHardware(scanner.hardware()),
                mapNetwork(scanner.network()),
                mapOwnership(scanner.ownership()),
                scanner.scanType(),
                scanner.scannerType());
        entity.assignTenant(resolveTenantId(scanner.ownership()));
        return entity;
    }

    private UserId resolveScannerUserId(final Scanner scanner) {
        if (scanner.ownership() != null && scanner.ownership().userId() != null) {
            return scanner.ownership().userId();
        }
        return scanner.userId();
    }

    private DepartmentCode resolveScannerDepartmentCode(final Scanner scanner) {
        if (scanner.ownership() != null && scanner.ownership().departmentCode() != null) {
            return scanner.ownership().departmentCode();
        }
        return scanner.departmentCode();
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

    private TenantId resolveTenantId(final OwnershipProfile ownership) {
        return ownership != null ? ownership.tenantId() : null;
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
