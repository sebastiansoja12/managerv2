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
                new DeviceIdDto(device.getDeviceId().value()),
                device.getDepartmentCode() != null ? new DepartmentCodeDto(device.getDepartmentCode().value()) : null,
                userId != null ? new UserIdDto(userId.value()) : null,
                username != null ? new UsernameDto(username.value()) : null,
                device.getOperatorId(),
                departmentId);
    }

    default DeviceAccessDto toAccess(final Device device, final DevicePair devicePair, final Instant now) {
        final Optional<DevicePair> pair = Optional.ofNullable(devicePair);
        final Optional<UserId> activeOperator = pair.flatMap(existing -> existing.activeOperator(now));
        return new DeviceAccessDto(
                device.getDeviceId().value(),
                device.getDeviceType().name(),
                device.getStatus().name(),
                device.getUserId() != null ? device.getUserId().value() : null,
                device.getDepartmentCode() != null ? device.getDepartmentCode().value() : null,
                device.getVersion(),
                device.getLastUpdate(),
                pair.map(DevicePair::isPaired).orElse(false),
                pair.map(DevicePair::getPairKeyExpiresAt).orElse(null),
                pair.map(DevicePair::getLoginTime).orElse(null),
                assignmentMode(device),
                pair.map(DevicePair::getLastSeenAt).orElse(null),
                activeOperator.map(UserId::value).orElse(null),
                activeOperator.flatMap(operator -> pair.map(DevicePair::getOperatorSessionExpiresAt)).orElse(null));
    }

    default String assignmentMode(final Device device) {
        return device.isShared() ? DeviceAssignmentMode.SHARED.name() : DeviceAssignmentMode.PERSONAL.name();
    }
}
