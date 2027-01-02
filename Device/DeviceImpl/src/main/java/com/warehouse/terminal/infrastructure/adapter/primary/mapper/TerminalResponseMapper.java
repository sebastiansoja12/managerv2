package com.warehouse.terminal.infrastructure.adapter.primary.mapper;

import java.time.Instant;

import org.mapstruct.Mapper;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.terminal.application.port.primary.result.DeviceActivationCodeIssue;
import com.warehouse.terminal.application.port.primary.result.DeviceActivationResult;
import com.warehouse.terminal.application.port.primary.result.DeviceHeartbeatResult;
import com.warehouse.terminal.application.port.primary.result.DeviceInformationResponse;
import com.warehouse.terminal.application.port.primary.result.DeviceOperatorSessionResult;
import com.warehouse.terminal.domain.enumeration.DeviceAssignmentMode;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.dto.DepartmentCodeDto;
import com.warehouse.terminal.dto.DeviceDto;
import com.warehouse.terminal.dto.DeviceIdDto;
import com.warehouse.terminal.dto.DeviceTypeDto;
import com.warehouse.terminal.dto.UsernameDto;
import com.warehouse.terminal.dto.VersionDto;
import com.warehouse.terminal.response.DeviceActivationCodeResponseDto;
import com.warehouse.terminal.response.DeviceActivationResponseDto;
import com.warehouse.terminal.response.DeviceHeartbeatResponseDto;
import com.warehouse.terminal.response.DeviceInformationResponseDto;
import com.warehouse.terminal.response.DeviceOperatorSessionResponseDto;

@Mapper
public interface TerminalResponseMapper {

    default DeviceDto mapToDeviceResponse(final Device device) {
        final DeviceIdDto deviceId = new DeviceIdDto(device.deviceId() != null ? device.deviceId().value() : null);
        final DeviceTypeDto deviceType = map(device.deviceType());

        final VersionDto version = version(device);
        final UsernameDto username = username(device);
        final DepartmentCodeDto departmentCode = departmentCode(device);
        final Instant lastUpdate = lastUpdate(device);
        final Boolean active = active(device);

        return new DeviceDto(deviceId, version, deviceType, username, departmentCode, lastUpdate, active,
                assignmentMode(device));
    }

    default String assignmentMode(final Device device) {
        final OwnershipProfile ownership = device.ownership();
        return ownership != null && ownership.isShared()
                ? DeviceAssignmentMode.SHARED.name()
                : DeviceAssignmentMode.PERSONAL.name();
    }

    default VersionDto version(final Device device) {
        try {
            return device.version() != null ? new VersionDto(device.version()) : null;
        } catch (final UnsupportedOperationException ignored) {
            return null;
        }
    }

    default UsernameDto username(final Device device) {
        try {
            return device.userId() != null ? new UsernameDto(String.valueOf(device.userId().value())) : null;
        } catch (final UnsupportedOperationException ignored) {
            return null;
        }
    }

    default DepartmentCodeDto departmentCode(final Device device) {
        try {
            return device.departmentCode() != null ? new DepartmentCodeDto(device.departmentCode().value()) : null;
        } catch (final UnsupportedOperationException ignored) {
            return null;
        }
    }

    default Instant lastUpdate(final Device device) {
        try {
            final Instant value = device.lastUpdate();
            return value != null ? value : device.updatedAt();
        } catch (final UnsupportedOperationException ignored) {
            return device.updatedAt();
        }
    }

    default Boolean active(final Device device) {
        try {
            return device.isActive();
        } catch (final UnsupportedOperationException ignored) {
            return null;
        }
    }

    DeviceTypeDto map(final DeviceType deviceType);

    DeviceInformationResponseDto map(final DeviceInformationResponse deviceInformationResponse);

    default DeviceActivationCodeResponseDto map(final DeviceActivationCodeIssue activationCodeIssue) {
        return new DeviceActivationCodeResponseDto(activationCodeIssue.activationCode().value(),
                activationCodeIssue.expiresAt());
    }

    default DeviceActivationResponseDto map(final DeviceActivationResult activationResult) {
        return new DeviceActivationResponseDto(mapToDeviceResponse(activationResult.device()),
                activationResult.pairKey().value(), activationResult.pairKeyExpiresAt());
    }

    default DeviceOperatorSessionResponseDto map(final DeviceOperatorSessionResult operatorSessionResult) {
        return new DeviceOperatorSessionResponseDto(mapToDeviceResponse(operatorSessionResult.device()),
                operatorSessionResult.sessionExpiresAt());
    }

    default DeviceHeartbeatResponseDto map(final DeviceHeartbeatResult heartbeatResult) {
        return new DeviceHeartbeatResponseDto(heartbeatResult.updateRequired(),
                heartbeatResult.operatorSessionExpiresAt());
    }
}
