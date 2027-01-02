package com.warehouse.terminal.infrastructure.adapter.primary.mapper;

import java.util.Locale;
import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.DeviceUserType;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.terminal.application.port.primary.command.*;
import com.warehouse.terminal.domain.enumeration.DeviceAssignmentMode;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.enumeration.NetworkType;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.Scanner;
import com.warehouse.terminal.domain.vo.*;
import com.warehouse.terminal.dto.DeviceIdDto;
import com.warehouse.terminal.dto.DeviceSettingsRequestDto;
import com.warehouse.terminal.dto.DeviceValidationRequestDto;
import com.warehouse.terminal.event.DeviceValidationEvent;
import com.warehouse.terminal.request.*;

@Mapper
public interface TerminalRequestMapper {

    default DeviceCreateCommand map(final DeviceCreateRequestDto request) {
        return DeviceCreateCommand.builder()
                .userId(new UserId(request.userId().value()))
                .departmentCode(new DepartmentCode(request.departmentCode().value()))
                .supplierCode(request.supplierCode() != null ? new SupplierCode(request.supplierCode().value()) : null)
                .version(request.version() != null ? request.version().value() : null)
                .deviceUserType(request.deviceUserType() != null ? DeviceUserType.valueOf(request.deviceUserType().name()) : null)
                .deviceType(request.deviceType() != null ? DeviceType.valueOf(request.deviceType().name()) : null)
                .scanType(request.scanType() != null ? Scanner.ScanType.valueOf(request.scanType().name()) : null)
                .scannerType(request.scannerType() != null ? Scanner.ScannerType.valueOf(request.scannerType().name()) : null)
                .identity(map(request.identity()))
                .hardware(map(request.hardware()))
                .software(map(request.software()))
                .network(map(request.network()))
                .security(map(request.security()))
                .location(map(request.location()))
                .build();
    }

    default DeviceUpdateCommand map(final DeviceUpdateRequestDto request) {
        return new DeviceUpdateCommand(
                map(request.deviceId()),
                new DeviceChanges(
                        request.deviceType() != null ? DeviceType.valueOf(request.deviceType().name()) : null,
                        request.active(),
                        mapStatus(request.status()),
                        map(request.identity()),
                        map(request.hardware()),
                        map(request.software()),
                        map(request.network()),
                        map(request.security()),
                        map(request.location()),
                        map(request.ownership()),
                        request.userId() != null ? new UserId(request.userId().value()) : null,
                        request.departmentCode() != null ? new DepartmentCode(request.departmentCode().value()) : null,
                        request.version() != null ? request.version().value() : null
                )
        );
    }

    default DeviceValidationRequest map(final DeviceValidationEvent event) {
        final DeviceValidationRequestDto request = event.getDeviceValidationRequest();
        return new DeviceValidationRequest(
                event.getProcessId(),
                event.getSourceServiceType(),
                event.getTargetServiceType(),
                event.getProcessType(),
                new DeviceId(request.deviceId().value()),
                new DepartmentCode(request.departmentCode().value()),
                new Username(request.username().value()),
                request.version().value(),
                DeviceUserType.valueOf(request.deviceUserType().name()),
                DeviceType.valueOf(request.deviceType().name()),
                request.active());
    }

    default DeviceSettingsRequest map(final DeviceSettingsRequestDto request) {
        return new DeviceSettingsRequest(new DeviceId(request.deviceIdValue()), request.crossCourierDelivery(),
                request.validateResponsibleUser(), request.validateDepartmentCode());
    }

    DeviceTypeChangeCommand map(final DeviceTypeRequestDto deviceTypeRequest);

    default DeviceId map(final DeviceIdDto deviceIdDto) {
        return new DeviceId(deviceIdDto.value());
    }

    DeviceUserRequest map(final DeviceUserRequestDto deviceUserRequest);

    @Mapping(target = "version", source = "version.value")
    DeviceVersionRequest map(final DeviceVersionRequestDto deviceVersionRequest);

    default DeviceIdentity map(final DeviceIdentityRequestDto request) {
        if (request == null) {
            return null;
        }
        UUID hardwareUuid = null;
        if (request.hardwareUuid() != null && !request.hardwareUuid().isBlank()) {
            hardwareUuid = UUID.fromString(request.hardwareUuid());
        }
        return new DeviceIdentity(
                request.assetTag(),
                request.barcode(),
                request.externalSystemId(),
                hardwareUuid,
                request.imei(),
                request.macAddress(),
                request.mdmDeviceId(),
                request.serialNumber()
        );
    }

    default DeviceHardware map(final DeviceHardwareRequestDto request) {
        if (request == null) {
            return null;
        }
        return new DeviceHardware(
                request.cpu(),
                request.hasCamera(),
                request.hasGps(),
                request.hasNfc(),
                request.hasScanner(),
                request.manufacturer(),
                request.model(),
                request.productName(),
                request.ramMb(),
                request.ruggedized(),
                request.screenResolution(),
                request.storageMb()
        );
    }

    default DeviceSoftware map(final DeviceSoftwareRequestDto request) {
        if (request == null) {
            return null;
        }
        return new DeviceSoftware(
                request.appVersion(),
                request.bootloaderVersion(),
                request.buildNumber(),
                request.developerModeEnabled(),
                request.firmwareVersion(),
                request.installedApps(),
                request.kernelVersion(),
                request.osName(),
                request.osVersion(),
                request.rooted()
        );
    }

    default DeviceNetwork map(final DeviceNetworkRequestDto request) {
        if (request == null) {
            return null;
        }
        final NetworkType networkType;
        if (request.networkType() == null) {
            networkType = NetworkType.UNKNOWN;
        } else {
            try {
                networkType = NetworkType.valueOf(request.networkType().toUpperCase());
            } catch (final IllegalArgumentException ex) {
                return new DeviceNetwork(
                        request.bluetoothMac(),
                        request.carrier(),
                        request.ipAddress(),
                        NetworkType.UNKNOWN,
                        request.publicIpAddress(),
                        request.roaming(),
                        request.simSerial(),
                        request.vpnConnected(),
                        request.wifiSsid()
                );
            }
        }
        return new DeviceNetwork(
                request.bluetoothMac(),
                request.carrier(),
                request.ipAddress(),
                networkType,
                request.publicIpAddress(),
                request.roaming(),
                request.simSerial(),
                request.vpnConnected(),
                request.wifiSsid()
        );
    }

    default SecurityProfile map(final DeviceSecurityRequestDto request) {
        if (request == null) {
            return null;
        }
        return new SecurityProfile(
                request.biometricEnabled(),
                request.certificateFingerprint(),
                request.compromised(),
                request.encrypted(),
                request.failedLoginAttempts(),
                request.lastSecurityScanAt(),
                request.screenLockEnabled(),
                request.secureBootEnabled(),
                request.securityPolicyVersion(),
                request.tamperDetected()
        );
    }

    default DeviceLocation map(final DeviceLocationRequestDto request) {
        if (request == null) {
            return null;
        }
        return new DeviceLocation(
                request.latitude(),
                request.longitude(),
                request.altitude(),
                request.accuracyMeters(),
                request.lastKnownAddress(),
                request.geoZone(),
                request.gpsEnabled(),
                request.lastLocationUpdateAt()
        );
    }

    default OwnershipProfile map(final DeviceOwnershipRequestDto request) {
        if (request == null) {
            return null;
        }
        return new OwnershipProfile(
                request.assignedAt(),
                request.assignedRole(),
                request.departmentCode() != null ? new DepartmentCode(request.departmentCode().value()) : null,
                request.previousUserId() != null ? new UserId(request.previousUserId().value()) : null,
                request.teamId() != null ? new TeamId(request.teamId()) : null,
                request.unassignedAt(),
                request.userId() != null ? new UserId(request.userId().value()) : null,
                request.vehicleId() != null ? new VehicleId(request.vehicleId()) : null,
                null,
                request.assignmentMode() != null
                        ? DeviceAssignmentMode.valueOf(request.assignmentMode().toUpperCase(Locale.ROOT))
                        : null
        );
    }

    default DeviceStatus mapStatus(final String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return DeviceStatus.valueOf(status.toUpperCase());
    }
}
