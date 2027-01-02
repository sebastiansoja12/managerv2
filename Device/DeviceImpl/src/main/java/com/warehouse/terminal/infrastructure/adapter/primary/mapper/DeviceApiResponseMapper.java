package com.warehouse.terminal.infrastructure.adapter.primary.mapper;

import java.time.Instant;
import java.util.Optional;

import org.mapstruct.Mapper;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.domain.enumeration.DeviceAssignmentMode;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DevicePair;
import com.warehouse.terminal.dto.DepartmentCodeDto;
import com.warehouse.terminal.dto.DeviceAccessDto;
import com.warehouse.terminal.dto.DeviceIdDto;
import com.warehouse.terminal.dto.UserIdDto;
import com.warehouse.terminal.dto.UsernameDto;
import com.warehouse.terminal.response.DeviceAuthenticationResponseDto;

@Mapper
public interface DeviceApiResponseMapper {

    default DeviceAuthenticationResponseDto toAuthenticationResponse(final Device device,
                                                                     final UserId userId,
                                                                     final Username username,
                                                                     final DepartmentId departmentId) {
        return new DeviceAuthenticationResponseDto(
                true,
                new DeviceIdDto(device.deviceId().value()),
                device.departmentCode() != null ? new DepartmentCodeDto(device.departmentCode().value()) : null,
                userId != null ? new UserIdDto(userId.value()) : null,
                username != null ? new UsernameDto(username.value()) : null,
                device.tenantId(),
                departmentId);
    }

    default DeviceAccessDto toAccess(final Device device, final DevicePair devicePair, final Instant now) {
        final Optional<DevicePair> pair = Optional.ofNullable(devicePair);
        final Optional<UserId> activeOperator = pair.flatMap(existing -> existing.activeOperator(now));
        return new DeviceAccessDto(
                device.deviceId().value(),
                device.deviceType().name(),
                device.status().name(),
                device.userId() != null ? device.userId().value() : null,
                device.departmentCode() != null ? device.departmentCode().value() : null,
                device.version(),
                device.lastUpdate(),
                pair.map(DevicePair::isPaired).orElse(false),
                pair.map(DevicePair::pairKeyExpiresAt).orElse(null),
                pair.map(DevicePair::loginTime).orElse(null),
                assignmentMode(device),
                pair.map(DevicePair::lastSeenAt).orElse(null),
                activeOperator.map(UserId::value).orElse(null),
                activeOperator.flatMap(operator -> pair.map(DevicePair::operatorSessionExpiresAt)).orElse(null));
    }

    default String assignmentMode(final Device device) {
        return device.isShared() ? DeviceAssignmentMode.SHARED.name() : DeviceAssignmentMode.PERSONAL.name();
    }
}
